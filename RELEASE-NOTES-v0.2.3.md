# MGU Store Installer v0.2.3

> **THIS APP IS UNTESTED ON A REAL BMW HEAD UNIT. USE AT YOUR OWN RISK. EMULATOR CHECKS DO NOT CONFIRM REAL-VEHICLE OPERATION.**

- Updated installer compatibility with upstream source `9fe6b80e5e11c9aca48a367f10efc03f4293825e` (14 December 2026).
- Checks writable storage, free space (including an expansion allowance and 512 MiB reserve) and free inodes before extracting a kit on the head unit.
- Waits for an earlier installation to finish and uses upstream's exclusive first-install slot to prevent overlapping uploads. Staging cleanup follows upstream's boot-marker rules.
- Retries temporary network failures, HTTP 429 and server errors up to three times. Package size and SHA-256 checks remain mandatory.
- After a connection loss, makes read-only reconnection checks for up to three minutes and reports a restart, a continuing installation or an uncertain result. The kit is never resent automatically.
- Refreshes bundled restart and coding checks from upstream, including its recognized MainApp entry points.
- Extends the operation wake-lock limit to cover waiting plus installation.

The icon, app-update settings, pinned SSH host-key verification and explicit private-key import remain. Current published Store, updater, deploy, renderer and uplink packages are fetched during installation. Existing installations can update those components through the head-unit Store.

Build and local verification details are in VALIDATION.md. No vehicle was contacted. Root SSH, valid coding, stable power and a working vehicle network are still required. No GitHub Release is created by this source update; release upload remains manual.
