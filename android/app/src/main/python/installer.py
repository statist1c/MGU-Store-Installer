"""Android port of upstream first-install, using the release's own deploy tool.

Only a published catalog is accepted. All artifacts require size and SHA-256.
Shell scripts in upstream_commands.json are copied verbatim from mgu-install.js.
"""
from concurrent.futures import ThreadPoolExecutor
import http.client
import gzip
import math
import socket
import urllib.error
import hashlib
import io
import json
import os
import re
import tarfile
import time
import urllib.request
from pathlib import Path

REPO = 'https://api.github.com/repos/robertnisipeanu/mgu-store'
HERE = Path(__file__).parent
COMMANDS = json.loads((HERE / 'upstream_commands.json').read_text())
ID = re.compile(r'[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}\Z')
CATALOG_ID = re.compile(r'[a-z0-9][a-z0-9_-]{0,63}\Z')
VERSION = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z')
NAME = re.compile(r'[a-zA-Z0-9][a-zA-Z0-9._@+-]{0,220}\.tgz\Z')
MAX_ARTIFACT = 160 * 1024 * 1024

def download_once(url, maximum, dest=None, accept='application/octet-stream'):
    if not url.startswith('https://'):
        raise ValueError('Package downloads require HTTPS')
    req = urllib.request.Request(url, headers={'Accept': accept, 'User-Agent': 'MGU-Store-Installer/0.2.3'})
    with urllib.request.urlopen(req, timeout=45) as response:
        if not response.url.startswith('https://'):
            raise ValueError('Refused insecure redirect')
        out = open(dest, 'wb') if dest else io.BytesIO()
        try:
            size = 0
            while True:
                data = response.read(128 * 1024)
                if not data:
                    break
                size += len(data)
                if size > maximum:
                    raise ValueError('Download exceeds size limit')
                out.write(data)
            return None if dest else out.getvalue()
        finally:
            out.close()

def download(url, maximum, dest=None, accept='application/octet-stream'):
    for attempt in range(3):
        try:
            return download_once(url, maximum, dest, accept)
        except urllib.error.HTTPError as error:
            if error.code != 429 and error.code < 500:
                raise
            error.close()
            if attempt == 2:
                raise
        except (urllib.error.URLError, TimeoutError, ConnectionError, socket.timeout, http.client.IncompleteRead):
            if attempt == 2:
                raise
        time.sleep(3 * (attempt + 1))


def kit_upload(kit, stage):
    """Upstream writable-mount, space, inode and exclusive-slot guards."""
    if not re.fullmatch(r'/var/opt/mgu-deploy-kit-[0-9]+', stage):
        raise ValueError('Unsafe staging path')
    size = expanded = 0
    with tarfile.open(kit, 'r:gz') as archive:
        for member in archive.getmembers():
            size += member.size + 4096
            if member.name.endswith('.tgz'):
                with gzip.GzipFile(fileobj=archive.extractfile(member)) as stream:
                    total = 0
                    while True:
                        chunk = stream.read(128 * 1024)
                        if not chunk:
                            break
                        total += len(chunk)
                        if total > MAX_ARTIFACT:
                            raise ValueError('Expanded package exceeds size limit')
                    expanded += total
    required = math.ceil((size + 2 * expanded) / 1048576) + 512
    return COMMANDS['upload'].replace('%REQUIRED_MIB%', str(required)).replace('%STAGE%', stage)


def run_held(ssh):
    reply = json.loads(str(ssh.run(COMMANDS['held'], '', 30)))
    if reply.get('rc') != 0:
        return None
    lines = [line.strip() for line in reply.get('out', '').splitlines() if line.strip()]
    if not lines:
        return None
    return dict(pid=lines[0] if len(lines) > 1 else None, boot=lines[-1])


def wait_for_earlier_run(ssh, say, maximum=3600):
    start = time.monotonic()
    silent_since = None
    announced = False
    while True:
        held = run_held(ssh)
        if held is None:
            if not announced:
                raise RuntimeError('Cannot read the head-unit installation lock. Check the connection before retrying.')
            if silent_since is None:
                silent_since = time.monotonic()
            if time.monotonic() - silent_since >= 180:
                raise RuntimeError('The head unit stopped answering while waiting for an earlier installation. Check the connection before retrying.')
        else:
            silent_since = None
            if not held['pid']:
                return held['boot']
            if not announced:
                say('An earlier installation is running on the head unit. Waiting for it to finish…')
                announced = True
        if time.monotonic() - start >= maximum:
            raise RuntimeError('An earlier installation is still running. No kit was uploaded. Inspect the head unit before retrying.')
        time.sleep(10)


def lost_during_install(ssh, boot, say, maximum=180):
    say('Connection lost during installation. Waiting for the head unit; the kit will not be sent again automatically.')
    start = time.monotonic()
    while True:
        held = run_held(ssh)
        if held:
            if held['boot'] != boot:
                detail = 'The head unit restarted during installation.'
            elif held['pid']:
                detail = 'Installation is still running on the head unit.'
            else:
                detail = 'Installation may not have finished.'
            raise RuntimeError(detail + ' Check the Store screen and read status before retrying.')
        if time.monotonic() - start >= maximum:
            raise RuntimeError('The head unit has not answered for three minutes. Check power and the connection before reading status or retrying.')
        time.sleep(10)


def validate_catalog(catalog, renderer=True, uplink=True):
    if catalog.get('schema') not in (1, 2) or not isinstance(catalog.get('components'), list):
        raise ValueError('Unsupported catalog schema')
    chosen, seen = [], set()
    for entry in catalog['components']:
        cid = entry.get('id', '')
        if not CATALOG_ID.fullmatch(cid) or cid in seen:
            raise ValueError('Invalid or duplicate component ID')
        seen.add(cid)
        a = entry.get('artifact', {})
        version = entry.get('version', '')
        if not isinstance(version, str) or not VERSION.fullmatch(version) or a.get('name') != cid + '@' + version + '.tgz':
            raise ValueError('Catalog artifact name must match its component ID and version')
        if not NAME.fullmatch(a.get('name', '')) or not re.fullmatch(r'[a-fA-F0-9]{64}', a.get('sha256', '')):
            raise ValueError('Catalog lacks safe filename or SHA-256')
        if type(a.get('size')) is not int or not 0 < a['size'] <= MAX_ARTIFACT:
            raise ValueError('Invalid artifact size')
        if entry.get('kind') not in ('app', 'tool'):
            raise ValueError('Invalid component kind')
        if entry.get('optional') and not ((cid == 'mgu-render' and renderer) or (cid == 'mgu-uplink' and uplink)):
            continue
        chosen.append(entry)
    if 'mgu-deploy' not in {e['id'] for e in chosen}:
        raise ValueError('Catalog has no deploy tool')
    return chosen

def checked_file(path, artifact):
    digest = hashlib.sha256()
    with open(path, 'rb') as stream:
        for data in iter(lambda: stream.read(128 * 1024), b''):
            digest.update(data)
    if os.path.getsize(path) != artifact['size'] or digest.hexdigest().lower() != artifact['sha256'].lower():
        raise ValueError('Checksum or size mismatch: ' + artifact['name'])

def deploy_files(path):
    with tarfile.open(path, 'r:gz') as archive:
        members = archive.getmembers()
        if len(members) > 2000 or sum(m.size for m in members) > MAX_ARTIFACT:
            raise ValueError('Oversized deploy archive')
        names = [m.name for m in members]
        if len(names) != len(set(names)):
            raise ValueError('Duplicate deploy members')
        def read(name):
            member = archive.getmember(name)
            if not member.isfile():
                raise ValueError('Deploy member is not a regular file')
            return archive.extractfile(member).read()
        raw = read('component.json')
        manifest = json.loads(raw)
        if manifest.get('id') != 'mgu-deploy' or not isinstance(manifest.get('files'), list):
            raise ValueError('Invalid deploy manifest')
        result = [('component.json', raw, 0o644)]
        used = {'component.json', 'run.sh', 'sources.json', 'artifacts', 'with'}
        for entry in manifest['files']:
            name = entry['path']
            if not ID.fullmatch(name) or name in used:
                raise ValueError('Unsafe deploy member')
            used.add(name)
            data = read('files/' + name)
            if hashlib.sha256(data).hexdigest() != entry['sha256']:
                raise ValueError('Deploy manifest checksum mismatch')
            mode = int(entry['mode'], 8)
            if mode & ~0o777:
                raise ValueError('Unsafe deploy mode')
            result.append((name, data, mode))
        if 'mgu-deploy.sh' not in used:
            raise ValueError('Missing deploy script')
        return result

def add_bytes(archive, name, data, mode=0o644):
    info = tarfile.TarInfo(name)
    info.size, info.mode, info.mtime = len(data), mode, int(time.time())
    archive.addfile(info, io.BytesIO(data))

def execute(ssh, command, path='', timeout=120):
    reply = json.loads(str(ssh.run(command, path, timeout)))
    if reply['rc'] != 0:
        raise RuntimeError('Remote command failed (%s): %s' % (reply['rc'], reply['err'][-2500:]))
    return reply['out']


def tiles_show(state):
    """Port of upstream mgu-install.js tilesShow for ID7 and ID8 status."""
    fb = state.get('fallback')
    if fb and state.get('unit', {}).get('hmi') == 'ID8' and 'listed_by_manager' in fb:
        apps = [c for c in state.get('components', []) if c.get('kind') == 'app']
        ours = ['robertn_store'] + fb.get('apps', [])
        shown = all((i > 0 and not any(c.get('id') == cid for c in apps)) or
                    any(c.get('id') == cid and c.get('tile_visible') is True for c in apps)
                    for i, cid in enumerate(ours))
        reason = state.get('live_installs', {}).get('reason', '')
        why = reason[5:] if not shown and not fb.get('active') and reason.startswith('off: ') else None
        return dict(shown=shown, why=why)
    if (not fb or 'manager_runs_copy' not in fb or state.get('unit', {}).get('hmi') == 'ID8'
            or not fb.get('apps') or state.get('retired_leftovers')):
        return dict(shown=True, why=None)
    if fb.get('manager_runs_copy') is True:
        return dict(shown=True, why=None)
    return dict(shown=False, why=fb.get('refused') or None)


def assess_status(lines, services):
    """Never turn missing/malformed status into a verified-ready result."""
    parts = lines.splitlines()
    if len(parts) != len(services) + 1:
        return dict(state='unknown', detail='Deploy status was incomplete. Review the log and read status again.')
    try:
        state = json.loads(parts[-1])
        if not isinstance(state, dict) or not isinstance(state.get('unit'), dict) or not isinstance(state.get('components'), list):
            raise ValueError('Status must be an object')
        if not any(isinstance(c, dict) and c.get('id') == 'robertn_store' and c.get('kind') == 'app'
                   for c in state['components']):
            return dict(state='unknown', detail='The deploy report does not list MGU Store. Review the log before installing or restarting.')
        tiles = tiles_show(state)
    except (ValueError, TypeError, AttributeError):
        return dict(state='unknown', detail='Deploy status could not be interpreted. Review the log before restarting.')
    running = all(value in ('active', 'absent') for value in parts[:-1])
    service_state = dict(zip(services, parts[:-1]))
    if tiles['why']:
        return dict(state='blocked', detail='Store tile cannot show: ' + str(tiles['why']), services=service_state)
    if running and tiles['shown']:
        return dict(state='ready', detail='Deploy reports services ready and Store tiles available.', services=service_state)
    return dict(state='restart-required', detail='Deploy reports setup pending. Restart the head unit to finish, then read status again.', services=service_state)


def status(ssh, optional_ids=('mgu-render', 'mgu-uplink')):
    services = [('mgu-updater', 'mgu-updater.service')]
    services += [(cid, cid + ('.socket' if cid == 'mgu-render' else '.service'))
                 for cid in optional_ids if cid in ('mgu-render', 'mgu-uplink')]
    deploy = 'sh /var/opt/mgu-deploy/mgu-deploy.sh'
    commands = ['if [ -e /var/opt/' + cid + '/current ]; then systemctl is-active ' + unit +
                 ' 2>/dev/null || true; else echo absent; fi' for cid, unit in services]
    commands += [deploy + ' status --json 2>/dev/null | tail -n 1']
    return assess_status(execute(ssh, '; '.join(commands), timeout=180), [cid for cid, _ in services])

def install(root, ssh, callback, renderer=True, uplink=True):
    root = Path(root)
    root.mkdir(parents=True, exist_ok=True)
    say = lambda text: callback.onLine(str(text))
    say('Checking head-unit coding…')
    coding = execute(ssh, COMMANDS['coding']).strip()
    if coding in ('default', 'invalid'):
        raise RuntimeError('Head-unit coding is %s. Restore HU_MGU coding before installing.' % coding)
    if coding != 'ok':
        raise RuntimeError('Coding check did not return a recognized result; installation stopped.')
    say('Reading published catalog…')
    release = json.loads(download(REPO + '/releases/tags/catalog', 8 << 20, accept='application/vnd.github+json'))
    asset = next((a for a in release.get('assets', []) if a['name'] == 'catalog.json'), None)
    if not asset:
        raise ValueError('No published catalog.json. Use the upstream computer installer for older releases.')
    catalog = json.loads(download(asset['browser_download_url'], 4 << 20))
    chosen = validate_catalog(catalog, renderer, uplink)
    files = []
    try:
        # Register every destination before workers start; the pool waits before cleanup.
        files.extend(root / entry['artifact']['name'] for entry in chosen)
        def fetch(entry):
            artifact = entry['artifact']
            say('Downloading and verifying ' + artifact['name'])
            path = root / artifact['name']
            download(artifact['url'], artifact['size'], path)
            checked_file(path, artifact)
        with ThreadPoolExecutor(max_workers=4) as pool:
            list(pool.map(fetch, chosen))
        kit = root / 'install-kit.tgz'
        files.append(kit)
        deploy = next(e for e in chosen if e['id'] == 'mgu-deploy')
        with tarfile.open(kit, 'w:gz', compresslevel=1) as archive:
            for name, data, mode in deploy_files(root / deploy['artifact']['name']):
                add_bytes(archive, name, data, mode)
            for entry in chosen:
                name = entry['artifact']['name']
                folder = 'with' if entry['id'] in ('mgu-render', 'mgu-uplink') else 'artifacts'
                archive.add(root / name, arcname=folder + '/' + name, recursive=False)
            add_bytes(archive, 'run.sh', COMMANDS['run'].encode(), 0o755)
            add_bytes(archive, 'sources.json', (HERE / 'sources.json').read_bytes())
        # The upstream deploy tool only cleans abandoned mgu-deploy-kit-<digits> directories.
        stage = '/var/opt/mgu-deploy-kit-' + str(time.time_ns())
        # Only the generated staging directory is removed. No supplied values enter shell text.
        command = kit_upload(kit, stage)
        boot = wait_for_earlier_run(ssh, say)
        say('Uploading verified kit. Keep the phone connected and vehicle on stable power.')
        reply = json.loads(str(ssh.run(command, str(kit), 3600)))
        if reply.get('rc') in (255, -1):
            lost_during_install(ssh, boot, say)
        if reply.get('rc') != 0:
            raise RuntimeError('Remote install failed (%s): %s' % (reply.get('rc'), reply.get('err', '')[-2500:]))
        say('Install command completed. Reading deploy status…')
        withs = [e['id'] for e in chosen if e['id'] in ('mgu-render', 'mgu-uplink')]
        result = status(ssh, withs)
        say(result['detail'])
        say('This is the deploy tool’s report; confirm the result on the head-unit screen.')
        return json.dumps(result)
    finally:
        for path in files:
            path.unlink(missing_ok=True)

def restart(ssh):
    reply = json.loads(str(ssh.run(COMMANDS['restart'], '', 120)))
    if reply['rc'] == 3:
        raise RuntimeError('An install is running on the head unit. Restart only after it finishes.')
    refused = re.search(r'\[Error\.\s*([^\]]*)\]', reply.get('out', '') + '\n' + reply.get('err', ''))
    if reply['rc'] != 0 or refused:
        reason = refused.group(1).strip() if refused else reply.get('err', '').strip() or 'SSH status ' + str(reply['rc'])
        raise RuntimeError('The head unit did not accept the restart: ' + reason)
    return reply['out']


def read_status(ssh):
    return json.dumps(status(ssh))
