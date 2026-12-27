# Upstream review — 27 December 2026

Compared v0.2.3's pinned `9fe6b80e5e11c9aca48a367f10efc03f4293825e` with upstream `99acbdb62c56f51999ffccbb2dfcf21d56624c3b` (26 December 2026).

## Android changes in v0.2.4

The Store tab can retrieve the head unit's saved diagnostic archives. It refreshes /api/state, accepts filenames matching upstream savedLogRe, and offers only that reported list. GET /api/saved?name= uses the existing private-address Phone access connection and bearer header; redirects are refused. Binary responses are capped at upstream savedLogMax (5.5 MiB) and checked for gzip magic, then saved through Android's document picker. The compressed file is preserved, without extracting it or persisting its access token. Archive hashes are not supplied by upstream; the gzip signature check is a format check, not an authenticity claim. A cancelled save clears the in-memory archive. No manifest permissions changed.

The retained installer source is refreshed. Its first-install command constants, source seed, lock/upload guard and tile-status logic remain identical to v0.2.3 and pass the retained contract tests. New computer-only USB-repository filename, title and recovery fixes do not map to Android features; no offline USB repository flow is added.

## Published components

Live verification used app-privacy 1.8.4, mgu-deploy 0.8.55, mgu-python 1.0.5, mgu-render 0.8.7, mgu-store-fonts 1.0.0, mgu-store-guard 1.0.1, mgu-updater 0.8.99, mgu-uplink 0.7.37 and robertn_store 0.9.66. The two new non-optional packages are already selected by the catalog-based installer. Head-unit rendering, Store, deploy and networking changes arrive through those original packages, rather than duplicate Android implementations.

## Validation and limits

See VALIDATION.md. Tests use an emulator and a private-address HTTP fixture, not a head unit. Real head-unit logs, physical phone routing, vehicle installation/restart and SSH negotiation remain unverified. The uppercase warning and selected icon remain.

---

# Upstream review — 15 December 2026

Compared v0.2.2's pinned `92de68eb324bbfea0ea0ce6c592e94129d29a341` with current upstream `9fe6b80e5e11c9aca48a367f10efc03f4293825e` (14 December 2026).

## v0.2.3 Android changes

The retained installer and its command data now match the reviewed revision. Coding checks recognize upstream's MainApp source/bundle entry points. Restart and read-only lock probes use upstream's boot-aware lock parsing.

Upload commands reproduce upstream kitUpload: writable /var/opt mount, free space based on the kit's files plus twice its expanded packages and a 512 MiB reserve, at least 2048 free inodes, a first-install slot in /run, per-boot staging markers and EXIT/signal cleanup traps. Python measures expanded gzip data as a bounded stream instead of holding a decompressed package in memory. The complete generated command is compared with upstream in the contract check.

Before uploading, the app polls an earlier deployment/first-install slot for up to an hour. If the connection is lost during upload/install, it reconnects for read-only boot/lock probes for up to three minutes. A loss never becomes a success report and never causes an automatic upload or install retry. The same pinned host fingerprint and imported identity remain required on reconnect.

Downloads retry transient network failures, HTTP 429 and 5xx up to three attempts with bounded backoff. Each retry starts its destination file again; size or checksum failures are not bypassed. The wake-lock maximum covers the earlier-install wait and the existing remote-operation timeout.

## Published components and Phone access

Live verification used app-privacy 1.8.1, mgu-deploy 0.8.45, mgu-python 1.0.3, mgu-render 0.6.34, mgu-updater 0.8.86, mgu-uplink 0.7.29 and robertn_store 0.9.60. All are downloaded from the published catalog, not bundled as modified head-unit code.

The updater now implements its HTTP server in Go. Its /api/state, /api/logs and /api/op routes, bearer authentication and source/account operations used by this app remain available. Native controls retain their existing scope. Computer-only key-folder discovery, desktop dialogs, persistent per-run log files, diagnostic discovery and uninstall are not ported. Android still imports an explicit private key, verifies host pins and offers bounded in-memory log export. The stricter requirement for a recognized positive coding result is retained.

## Validation and limits

See VALIDATION.md. The uppercase real-vehicle warning and selected logo are retained. No real head unit or physical connection was tested, and no GitHub Release is created.

---

# Upstream review — 3 December 2026

Compared the previous pinned revision `fc5750a8474359ad20c1c01cf29d997ff7f2d621` with current upstream HEAD `92de68eb324bbfea0ea0ce6c592e94129d29a341` (1 December 2026).

## Android changes in v0.2.2

The retained installer and its command constants/source seed match the new revision. The restart command validates the lock PID and boot ID, disables glob expansion and uses a per-process temporary restart marker. First-install downloads use four workers and gzip level 1; each artifact still requires exact size and SHA-256. All workers finish before failure cleanup, and a failed download cannot reach SSH upload. Status uses one JSON probe instead of running deploy status twice.

The source seed includes owner-qualified repository IDs and hexlay/idrive7-system-monitor. This applies when upstream seeds a new configuration; the Android app does not rewrite existing car sources.

## Component updates and scope

The published catalog currently offers app-privacy 1.7.7, mgu-deploy 0.8.36, mgu-python 1.0.3, mgu-render 0.6.29, mgu-updater 0.8.65, mgu-uplink 0.7.20 and robertn_store 0.9.48. They are downloaded and verified during installation, so their head-unit fixes require no duplicate Android implementation. No unpublished head-unit code is bundled.

The upstream Phone API retains the source-probe/source-add/source-remove and token-add/token-remove requests used here. Its source-probe response channels remain compatible. The current upstream Phone page additionally provides component management and Wi-Fi controls. The native app retains its existing subset; README documents this scope. Computer-only path quoting, Windows SSH binding, ENET discovery and uninstall changes do not map to existing Android features.

## Validation and limits

See VALIDATION.md for local checks. Real-car installation, physical phone routing and restart behavior remain unverified. The uppercase README warning is retained. No GitHub Release is created by this update; the maintainer uploads releases manually.

---

# Upstream compatibility review — v0.2.1

Reviewed 15 November 2026 against mgu-store HEAD `fc5750a8474359ad20c1c01cf29d997ff7f2d621`. This is the same upstream revision originally retained; this review fixes Android-port differences rather than claiming a new upstream release.

## Changes

1. **Abandoned installation kits:** upstream `deploy/unit/mgu-deploy.js` only cleans directories matching `mgu-deploy-kit-<digits>`. Android's `mgu-deploy-kit-android-<timestamp>` did not match. Android now uses a numeric timestamp suffix, while retaining unique private staging directories.
2. **Restart refusals:** upstream `offerRestart` checks both SSH exit status and `[Error. ...]` output because `nsm_control` can exit zero on refusal. Android now checks both, and reports an install-lock refusal explicitly.
3. **Post-install verification:** upstream checks service states plus the deploy tool's JSON tile/fallback report. Android now ports the ID7/ID8 tile rules, checks the selected services and reports ready, restart required, blocked or unknown. Missing/malformed status or a report that does not list the Store cannot produce a ready verdict. Read status uses the same interpretation. No restart happens automatically.
4. **Catalog identity:** upstream requires `<id>@<version>.tgz`, strict component IDs and x.y.z versions. Android now enforces that match, preventing multiple entries from aliasing a local artifact filename.
5. **Phone access errors:** upstream returns useful JSON errors for refused source operations and an unavailable updater. Android now includes those details instead of showing only an HTTP number. Its operation set remains limited to the upstream phone API; no nonexistent install/update endpoint has been added.

## Validation

- Thirteen Python regression tests passed, including numeric staging, a complete mocked installation, restart refusal with exit zero, install-lock refusal, component identity, and ID7/ID8 readiness cases.
- `tools/check_upstream_contract.py` verified verbatim RUN_SH / CODING_CHECK / RESTART data, seeded sources and ten tile cases against the retained upstream JavaScript itself.
- Current public catalog and all seven selected packages downloaded and passed size/SHA-256 checks. The generated deploy kit passed validation. SSH was mocked; no head unit was contacted.
- Android build/lint, full packaged license verification and emulator Python/network smoke checks passed.
- Same-certificate in-place emulator update from v0.2.0 to v0.2.1 passed. No private data was erased by uninstalling.

## Deliberate scope and limits

Existing root SSH, valid coding, stable power and a working vehicle route remain necessary. This Android app still does not implement the computer installer's diagnostic host discovery, SSH jump hosts, private-release authentication, offline kit import or full uninstall. The explicit legacy RSA option and host-key verification remain. The selected logo is unchanged.

Real-car installation, SSH negotiation against a real head unit, physical phone routing and hardware restart results remain unverified. A ready message is the deploy tool's report, not independent physical validation. No new GitHub Release is published by this review; the corrected APK and source are prepared for maintainer review/distribution.
