# HerGram v2.4.1 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifacts

- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.4.1` (`versionName=13.1.1`, `compileSdk=36`, `targetSdk=36`)
- **Signer (`apksigner verify`)**: Valid (`v1` + `v2` + `v3`, 1 signer — `CN=dlz10, OU=HerGram, O=HerMax Studio, L=Moscow, ST=Moscow, C=RU`)

| Build | File | ABI | versionCode | Size | SHA-256 |
|---|---|---|---|---|---|
| **Universal (All devices)** | `build/HerGram-2.4.1-universal.apk` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | `72390` | `71,142,941` bytes | `e2be99d16182aa3cafa3c089aedbf57f3760b2856eaea248662c35c528ae8dbd` |
| **64-bit (`arm64-v8a`)** | `build/HerGram-2.4.1-arm64.apk` | `arm64-v8a` | `72399` | `39,808,066` bytes | `908cce62074d48bb24160fde5ee4c888018391fa848a979fd4e21ec09ccaf593` |
| **32-bit (`armeabi-v7a`)** | `build/HerGram-2.4.1-arm32.apk` | `armeabi-v7a` | `72391` | `38,624,326` bytes | `0aaeff7ccca8de30cca01265bf20233f53931cd1d71b196c80bd755f4eb4e012` |

## What's Fixed in v2.4.1

- **Author Username Update (`@HerDlz`)**: Updated all contact/support links (`HerBrand.AUTHOR_HANDLE` / `AUTHOR_URL`, badges/supporter dialogs, invites, plugins, kitty vault) from `@dlz10` to `@HerDlz` (`https://t.me/HerDlz`).
- **Dark Settings ActionBar & Contrast Fix (`HerTheme`)**: Stopped tinting `Theme.key_actionBarDefault` with bright pastel `primary` in dark/AMOLED themes, restoring dark top bars with high-contrast white titles and icons in Settings and Profiles.
- **Liquid Glass Profile Buttons (`ProfileActivity`, `ProfileActionsView`)**: Replaced solid white profile action buttons (`Выбрать фото / Изменить / Настройки`, `Чат / Звук / Звонок`) with translucent smoked Liquid Glass capsules featuring a 1dp glass rim and crisp white text/icons.
- **Monochrome / Gray Glass Accent (`HerTheme`, `HerDesign`)**: Replaced blinding near-white and brownish monochrome/Monet fills with clean cool smoked-graphite accents, glass strokes, and crisp readable counter badges (`GlassTabView`, `MainTabsActivity`) + cleaner droplet transparency (`HerGlassLens`).
