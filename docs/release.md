# HerGram v2.0 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifact

- **File**: `build/HerGram-2.0-arm64.apk`
- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.0` (`versionName=13.1.1`, `versionCode=72379`, `compileSdk=36`, `targetSdk=36`)
- **ABI**: `arm64-v8a` (lightweight arm64 build without embedded scripting runtimes)
- **Size**: `39,656,091` bytes (`~37.82 MiB`)
- **SHA-256**: `c95f01ec89d89537aea0e168331acd3fd81ae8c331c0b8baffbd58accd661bea`
- **Signature (`apksigner verify`)**: Valid (`v1` + `v2`, 1 signer)

## Highlights for Site / Release Post

- **HerMax Material You 3 & Scalloped Identity**: Proprietary violet seed theme (`#633FA8`), optional Android 12+ wallpaper Monet tinting, 6 selectable free HerMax launcher icons, and 4 avatar silhouettes (`Круг`, `Сквиркл`, `Волна 12`, `Скруглённая карточка`).
- **Cloud Badges & Cloud Profile**: Automatic background sync with Firebase Realtime Database (`hermax-app`); owner-managed verified/custom badges via `tools/badge_admin.py` + custom profile header banners & gradients (`HerProfileCloud`).
- **Chat Protection & Utilities**: Remote Anti-Delete (`[Удалено]` marker), local Edit History viewer (`История изменений`), automatic tracking-parameter stripping in `Browser`, daily conversation streaks (`🔥`), music lyrics sheet, and Streamer Privacy mode (phone/username masking + `FLAG_SECURE`).
- **Kitty Easter Eggs & Community**: Hidden HerMax kitty mascot gallery with procedural purr audio (`HerKittyVault`, triggered by 7 quick taps on the Chats bottom tab or via HerGram Studio) plus direct invite to official Telegram channel `https://t.me/HerDlz10`.

## Checklist for Next Agent (GitHub & Website Release)

1. Wait for owner (`@dlz10`) device smoke test on `build/HerGram-2.0-arm64.apk`.
2. Ensure no credentials exist in repo (`tools/badge_admin.py` uses local user `firebase-tools` config outside the repository — do **not** commit credentials).
3. Publish repository `C:\Users\Home\Desktop\HerGram` as **Source-Available (Read-Only / All Rights Reserved)** preserving `LICENSE`, `NOTICE`, and SPDX headers in all files.
4. Attach `build/HerGram-2.0-arm64.apk` (`SHA-256: c95f01ec89d89537aea0e168331acd3fd81ae8c331c0b8baffbd58accd661bea`) to GitHub Release & website download card linking `@HerDlz10`.
