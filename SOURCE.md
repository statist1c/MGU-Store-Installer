# Source code and release provenance

Project source and build files: https://github.com/statist1c/MGU-Store-Installer

## Published v0.2.4 APK

- [Release and downloads](https://github.com/statist1c/MGU-Store-Installer/releases/tag/v0.2.4); version `0.2.4`, Android versionCode `6`.
- APK: `MGU-Store-Installer-v0.2.4.apk`; SHA-256 `b60fc0bd55e2cf287ced49bb4aa0820c37a93aaba3afabb28ec9453c1af947b8`.
- Corresponding source commit: [`3fdd7d89742430106d899c60dff5242eec970089`](https://github.com/statist1c/MGU-Store-Installer/tree/3fdd7d89742430106d899c60dff5242eec970089).
- Matching source ZIP: `MGU-Store-Installer-v0.2.4-source.zip`; SHA-256 `75b3f2165ddaee7c762c595f2c964d37208a299fa21d14f9a61fdab31348b874`.
- Uploaded APK and source-archive digests were verified against the local files. The release includes the matching checksum file.

Later documentation updates do not change this APK or source archive.

## Published v0.2.3 APK

- [Release](https://github.com/statist1c/MGU-Store-Installer/releases/tag/v0.2.3); version `0.2.3`, Android versionCode `5`.
- APK: `MGU-Store-Installer-v0.2.3.apk`; SHA-256 `74e2a36e8df723d9db81342fd4a5683d3cdfdcdd643308c463e433564ebbff77`.
- Corresponding source commit: [`eec26da0ee99aac49dcdeb7737a8f60704faf973`](https://github.com/statist1c/MGU-Store-Installer/tree/eec26da0ee99aac49dcdeb7737a8f60704faf973).
- [Matching source ZIP](https://github.com/statist1c/MGU-Store-Installer/releases/download/v0.2.3/MGU-Store-Installer-v0.2.3-source.zip); SHA-256 `c7ab51e475f9fa33f48f1ce75b1f617ee616c537e819c3dc1b2af50657f04646`.
- [Checksums](https://github.com/statist1c/MGU-Store-Installer/releases/download/v0.2.3/MGU-Store-Installer-v0.2.3-SHA256SUMS.txt). Uploaded asset digests were verified against local files.

Later README/provenance updates do not change this APK or its matching source archive.

## Published v0.2.0 APK

- File: `MGU-Store-Installer-v0.2.0.apk`
- SHA-256: `dad6d235c41137e4b236611cadb4f1d7b5ff6794a1aa4154d0e88f5d0c60ddb9`
- Application version: `0.2.0`; Android versionCode: `2`.
- Corresponding application source: [`ef8e1507fd097c415871d4502699cf2c3c9779a3`](https://github.com/statist1c/MGU-Store-Installer/tree/ef8e1507fd097c415871d4502699cf2c3c9779a3).
- [Download that source revision](https://github.com/statist1c/MGU-Store-Installer/archive/ef8e1507fd097c415871d4502699cf2c3c9779a3.zip).

The release asset digest was checked against the locally built APK when this record was added. Later README/license improvements do not change that binary. The source includes Java/Python code, retained upstream installer, resources, Gradle wrapper and build configuration. Build instructions are in `README.md`.

## Dependency sources

| Component | Source |
| --- | --- |
| mgu-store | https://github.com/robertnisipeanu/mgu-store/tree/99acbdb62c56f51999ffccbb2dfcf21d56624c3b |
| JSch 2.28.8 | https://github.com/mwiede/jsch/tree/jsch-2.28.8 |
| Bouncy Castle 1.87 | https://github.com/bcgit/bc-java/tree/r1rv87 |
| Chaquopy 17.2.0 runtime, Android patches and build scripts | https://github.com/chaquo/chaquopy/tree/17.2.0 |
| CPython 3.13.16 | https://github.com/python/cpython/tree/v3.13.16 |
| Python native dependency build recipes | https://github.com/beeware/cpython-android-source-deps |
| OpenSSL 3.5.9 | https://github.com/openssl/openssl/tree/openssl-3.5.9 |
| libffi 3.4.4 | https://github.com/libffi/libffi/tree/v3.4.4 |
| bzip2 1.0.8 | https://sourceware.org/pub/bzip2/bzip2-1.0.8.tar.gz |
| XZ 5.4.6 | https://github.com/tukaani-project/xz/tree/v5.4.6 |
| SQLite | https://sqlite.org/download.html |
| Gradle 8.9 | https://github.com/gradle/gradle/tree/v8.9.0 |

Embedded pyelftools/setuptools and libc++ notices are included in `LICENSES/`; their integration is retained in Chaquopy's runtime/build recipe. The project uses the cited Chaquopy Android distribution, not a custom unpublished Python fork.

## Later releases

For each APK release, retain its exact source revision and build configuration, provide a matching source archive or immutable source link alongside the APK, preserve `LICENSE`, `COPYRIGHT.md` and dependency notices, and record the final signed APK's SHA-256. Recheck resolved dependency versions and notice files when upgrading them.

Never include SSH private keys, signing keystores or tokens in public archives. This license update does not rebuild or replace existing release assets.
