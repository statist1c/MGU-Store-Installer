# MGU Store Installer v0.2.4

> **THIS APP IS UNTESTED ON A REAL BMW HEAD UNIT. USE AT YOUR OWN RISK. EMULATOR CHECKS DO NOT CONFIRM REAL-VEHICLE OPERATION.**

- Added **Store → Download saved head-unit log** for diagnostic archives listed by the current upstream Phone access API.
- Select a saved archive, then choose where to save its original `.txt.gz` file using Android's file picker. On the head unit, use **Store → Settings → Save logs** first.
- Validates archive filenames, limits downloads to upstream's 5.5 MiB maximum, refuses redirects and checks the gzip signature. Access tokens stay in the Authorization header. No new permissions are required.
- Updated the retained original installer to `99acbdb62c56f51999ffccbb2dfcf21d56624c3b` (26 December 2026).
- Verified compatibility with all nine current published components, including the new required Store fonts and guard packages, which the installer already selects automatically.

The icon, app-update controls and existing installation safeguards remain. Older updaters without saved archives show an empty-list message. Real-vehicle validation remains pending; root SSH, valid coding, stable power and a working vehicle network are still required.
