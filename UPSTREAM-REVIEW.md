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
