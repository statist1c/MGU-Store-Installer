# v0.2.4 validation — 27 December 2026

- Twenty-two Python installer regression tests passed on the host and inside Android's embedded Python runtime.
- Upstream contract check passed against retained `99acbdb62c56f51999ffccbb2dfcf21d56624c3b`: command constants, source seed, ten ID7/ID8 tile scenarios, and the complete generated upload command/expansion reserve.
- Live catalog integration verified sizes/SHA-256 of all nine current published components, including Store fonts and guard. The generated kit had 30 members. SSH was mocked; no vehicle contacted.
- Saved-log Android tests verified upstream-format filenames, path/query/newline rejection, byte-preserving gzip downloads, invalid-format rejection and archive-size limits. A server bound to the emulator's private IPv4 interface verified the exact GET route and bearer header; HTTP 200 succeeded, redirects were refused, and 401/404 produced the expected errors. This was simulated HTTP, not a head unit.
- Android assembleDebug, lint and instrumentation compilation passed. Lint has existing warnings and no errors. No manifest permission changes.
- In-place x86-64 emulator upgrade from v0.2.3 to v0.2.4 passed. Runtime smoke also passed SHA-256, Phone access URL validation and live GitHub HTTPS metadata.
- The new Store-tab control was captured and visually inspected. End-to-end selection and saving through a real document provider, cancelled-save UI, dark-theme regression and physical phone routing were not fully exercised.
- APK legal-notice verification passed. APK signer matches prior builds: certificate SHA-256 `8b7e339ac0b43580b6db9d5723d814c1df4102ca321db492b604c03eb60a4271`.
- Real-car installation, SSH, logs, restart and network adapters remain unverified. The uppercase warning is retained.

---

# v0.2.3 validation — 15 December 2026

- Twenty-two Python regression tests passed on host Python 3.13 and inside the Android APK runtime. New cases cover bounded HTTP/network retries, replacement of partial downloads, permanent-error refusal, lock/slot waits, unavailable/stuck preflight, lost-connection diagnoses and unsafe stage rejection.
- Upstream contract check passed against retained `9fe6b80e5e11c9aca48a367f10efc03f4293825e`: run/coding/restart/lock commands, upload template, source seed, ten tile-status cases, and the complete generated upload command with expanded-package space reserve.
- Live catalog integration downloaded and checked all seven currently published artifacts (app-privacy 1.8.1, mgu-deploy 0.8.45, mgu-python 1.0.3, mgu-render 0.6.34, mgu-updater 0.8.86, mgu-uplink 0.7.29, robertn_store 0.9.60). The 23-member kit passed inspection. SSH was mocked; no head unit contacted.
- Android assembleDebug, lint and instrumentation compilation passed. Lint has existing warnings and no errors.
- In-place x86-64 emulator upgrade from v0.2.2 to v0.2.3 passed. Runtime smoke verified Python imports, bundled commands, SHA-256, private Phone-access URL validation, live GitHub HTTPS metadata and all 22 embedded regression tests.
- APK legal-notice verification passed. APK signer matches prior supplied builds: certificate SHA-256 `8b7e339ac0b43580b6db9d5723d814c1df4102ca321db492b604c03eb60a4271`.
- Reconnect code compiled and mocked backend outcomes passed; no physical SSH disconnect/reboot, head-unit shell guard, storage condition, install or network adapter was exercised on real hardware. No full UI regression claimed. Real-vehicle validation remains pending.
- No GitHub Release created; release upload remains manual.

---

# v0.2.2 validation — 3 December 2026

- Fifteen Python regression tests passed, including parallel-download failure cleanup and the single JSON status probe.
- Upstream contract check passed: command constants, source seed and ten ID7/ID8 tile scenarios match retained upstream `92de68eb324bbfea0ea0ce6c592e94129d29a341`.
- All seven current public release artifacts passed size/SHA-256 verification; assembled kit passed inspection. SSH was mocked; no vehicle contacted.
- Android assembleDebug, lint and instrumentation compilation passed. Lint reports existing warnings; no errors.
- In-place x86-64 Android emulator upgrade from v0.2.1 to v0.2.2 passed. Runtime smoke passed embedded Python, bundled commands, SHA-256, Phone access URL validation and live GitHub HTTPS metadata.
- Packaged legal-notice hashes and full notice assets passed verification. APK signer matches prior supplied APKs (SHA-256 certificate `8b7e339ac0b43580b6db9d5723d814c1df4102ca321db492b604c03eb60a4271`).
- Initial install attempts on two existing 32-bit emulators could not run the 64-bit APK. Validation used the compatible x86-64 emulator; supported APK ABIs remain ARM64 and x86-64.
- No real head unit, physical phone/adapter, SSH session to a vehicle or hardware restart was tested. No GitHub Release created.

---

# Validation — v0.2.1

Date: 15 November 2026. See [UPSTREAM-REVIEW.md](UPSTREAM-REVIEW.md) for the source comparison and regression details.

Android build/lint, 13 Python tests, 10 upstream parity cases, live public-package verification with mocked SSH, complete APK license assets, and Android/Python smoke checks passed. The emulator accepted a same-certificate in-place update from versionCode 2 to 3. Real-car testing remains pending.

## Earlier validation

# Validation — v0.2.0

Date: 15 November 2026. AI implementation: Codex, GPT-6.1. Human review: pending.

- Android assembleDebug, lint and instrumentation APK compilation: passed.
- Six Python installer tests: passed.
- Sixteen pure-Java SemVer precedence/validation cases: passed.
- Android x86-64 emulator: embedded Python, bundled upstream commands, SHA-256, private Phone access URL validation and live GitHub HTTPS metadata smoke checks passed.
- Replaced installed v0.1.0-preview (versionCode 1) with v0.2.0 (versionCode 2) using Android's in-place update: passed without uninstall.
- APK signing certificate matches original locally delivered v0.1.0-preview. SHA-256 certificate fingerprint: 8b7e339ac0b43580b6db9d5723d814c1df4102ca321db492b604c03eb60a4271.
- Settings update controls visible; Check now reached GitHub and reported no newer compatible release. Persisted periodic job 7101 registered for daily checks with a network constraint.
- Manifest/resource checks passed for protected job services, read-only APK provider and narrowly scoped permissions.
- No real-car operation was performed. A complete future-release download, verification and Android-install cycle and OEM background behavior remain unverified. APK is debug-signed and includes ARM64 and x86-64 libraries; ARM64 physical runtime was not tested.

## Original installer validation

# Validation — 0.1.0-preview

Date: 14 November 2026. AI implementation: Codex, GPT-6.1. Human review: pending.

- `assembleDebug` and Android lint: passed; remaining warnings concern English text localization and a redundant resource qualifier.
- Six Python tests: passed. Cover optional component selection, duplicate/unsafe catalog entries, size/SHA-256 mismatch rejection, deploy-manifest path/hash checks, coding rejection, and remote failure propagation.
- Public-release integration: passed against catalog commit `fc5750a8474359ad20c1c01cf29d997ff7f2d621`. Downloaded and verified all seven selected artifacts and their sizes/hashes. Verified deploy manifest files and assembled the 23-member kit (approximately 22.9 MB). **SSH was mocked; nothing was uploaded to a head unit.**
- Android x86-64 emulator: APK installed and launched. Embedded Python imported the installer and command data; SHA-256 worked; private-address/token URL validation passed; live HTTPS GitHub release metadata downloaded successfully.
- Native light/dark layout, tab navigation and launcher artwork visually inspected in the emulator.
- APK signature and package metadata verified with Android build tools.

Not validated: real-car SSH negotiation, host fingerprint comparison with a real unit, encrypted user keys on vehicle hardware, physical USB Ethernet routing, simultaneous car hotspot/mobile internet on a phone, install/restart results, real Phone access API end-to-end behavior, or ARM64 runtime execution. ARM64 native libraries are packaged. Upstream itself describes iDrive 8 real-car support as untested.

This is a working build and an experimental Android port, not a vehicle-certified release. Review `README.md` before use.
