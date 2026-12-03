# MGU Store Installer v0.2.2

**UNTESTED ON A REAL BMW HEAD UNIT. EMULATOR CHECKS DO NOT CONFIRM REAL-VEHICLE OPERATION.**

- Updated the retained upstream installer and command data to `92de68eb324bbfea0ea0ce6c592e94129d29a341` (1 December 2026).
- Safer restart lock parsing and boot-marker handling, matching upstream.
- Updated initial sources with owner-qualified IDs and hexlay/idrive7-system-monitor. These seed a new setup; existing sources are preserved by upstream.
- Download and verify up to four packages concurrently; use fast compression for the installation kit. Failed downloads stop installation and clean local files after workers finish.
- Read deployment status with one JSON probe, matching upstream.
- Updated documentation for the expanded upstream Phone page. Native source/account controls are retained; additional upstream component/Wi-Fi controls are available through that page or the head-unit Store.

The app downloads the current published upstream packages during installation; it does not bundle a fixed Store/deploy/updater/renderer/uplink release. Existing root SSH access, valid coding and a working vehicle network remain required. Icon and app-update controls are unchanged. No real vehicle was contacted during validation.
