# HerGram v2.1 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifact

- **File**: `build/HerGram-2.1-arm64.apk`
- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.1` (`versionName=13.1.1`, `versionCode=72379`, `compileSdk=36`, `targetSdk=36`)
- **ABI**: `arm64-v8a` (lightweight arm64 build)
- **Size**: `39,678,722` bytes (`~37.8 MiB`)
- **SHA-256**: `0858b29759ea8ab20a74b7cf5164d755c7e38f2404d0d00c1512da76caf682eb`
- **Signature (`apksigner verify`)**: Valid (`v1` + `v2`, 1 signer)

## Highlights for Site / Release Post

- **Cloud Badges v3 (Users, Groups & Channels + Activation Codes & Links)**: 28 Material You 3 Duotone vector badges (4 crest shapes, gradient fills, up to 3 badges side-by-side) including **Supporter** / **Patron** / **Donor Kitty** for project donors. Complex activation codes (`ABCD_123FHG456`) and deep/web links (`tg://hergram?badge=...` & `https://herstore.pages.dev/#hergram-code=...`) verified with ECDSA P-256 and bounded `1..5000` activations in Firebase RTDB. Normalized `-100...` IDs and full hooks across chats, headers, profiles, message authors, and member lists.
- **AyuGram 2.0**: Deleted messages render softly grayed & desaturated with an `удалено · ` footer label; edited messages morph smoothly over 420 ms with edit counts `(N)` and an animated word-level diff history sheet.
- **Rich Customization & Utilities**: 10 theme seeds + custom HEX picker, chat bubble tint intensity & radius (`4–22 dp`), chat font size (`13–20 sp`), 8 avatar shapes, 6 free launcher icons, call confirmation guard, one-tap copyable Telegram/Channel ID row in profiles, CleanLink tracking stripper, daily streaks, lyrics reader, and HerKittyVault easter egg.

## Checklist for Next Agent (GitHub & Website Release)

1. Wait for owner (`@dlz10`) device smoke test on `build/HerGram-2.1-arm64.apk`.
2. Ensure no credentials exist in repo (`tools/badge_admin_secret.json` is gitignored and `APP_ID`/`APP_HASH` are omitted from `patch/telegram_hooks.patch`).
3. Publish repository `C:\Users\Home\Desktop\HerGram` as **Source-Available (Read-Only / All Rights Reserved)** preserving `LICENSE`, `NOTICE`, and SPDX headers in all files.
4. Attach `build/HerGram-2.1-arm64.apk` (`SHA-256: 0858b29759ea8ab20a74b7cf5164d755c7e38f2404d0d00c1512da76caf682eb`) to GitHub Release `v2.1` & update HerStore website release card linking `@HerDlz10`.
