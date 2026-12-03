# HerGram v2.2 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifact

- **File**: `build/HerGram-2.2-arm64.apk`
- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.2` (`versionName=13.1.1`, `versionCode=72379`, `compileSdk=36`, `targetSdk=36`)
- **ABI**: `arm64-v8a` (lightweight arm64 build)
- **Size**: `39,690,142` bytes (`37.9 MB`)
- **SHA-256**: `1c59e825c519ad988136bb7ed231583cfe8b3ea1f6e5736eab63647a9a7f7977`
- **Signature (`apksigner verify`)**: Valid (`v1` + `v2`, 1 signer)

## Highlights for Site / Release Post

- **iOS 26 Liquid Glass Floating Tabs (`HerGlassLens`, `MainTabsLayout`, `MainTabsActivity`)**: Smooth translucent frosted capsule sliding across bottom tabs with spring physics on tap and drag (`160 ms` scrub), vertical droplet bulge beyond bar edges, optical `1.075×` active tab magnification, and iridescent Cyan → White → Amber → Rose → Violet `SweepGradient` chromatic dispersion rim (Soft / Balanced / Vivid levels in Appearance settings).
- **Material You 3 Live Preview & Changelog Updater (`HerAppearanceActivity`, `HerUpdater`)**: Real-time interactive preview card inside **Оформление и иконки** showcasing avatar shapes, theme seed accents, chat bubble radius/font/tint, and an interactive mini Liquid Glass dock; `HerUpdater` displays a styled *"Что нового в HerGram vX.Y"* modal with changelog bullets and direct APK download.
- **Stealth Privacy («Невидимка и Нечиталка», `HerPrivacy`, `MessagesController`)**: Suppresses outgoing `readHistory`/`channels.readHistory`/`readDiscussion`/`readSavedHistory`/`readEncryptedHistory` RPCs while clearing local unread counters, hides `typing…`/`recording` status, suppresses voice/video note `readMessageContents` acknowledgements, confirms sticker sends before accidental taps, and adds a quick toggle in the chats menu.
- **AyuGram 2.1 (`HerAntiDelete`, `HerChatToolsActivity`, `ChatActivity`)**: Stores rich metadata (chat title, sender, message text snippet, timestamp, up to 500 entries) in `hergram_deleted_log.json`, adds a copyable **Архив удалённых (N)** modal dialog in Chat Tools and the chats menu, keeps desaturated gray bubbles (`удалено · `), and shows edit counts `(N)` in the `"История изменений (N)"` menu option.
- **Badge Admin PC Broadcaster (`tools/badge_admin.py`)**: Added `--post` CLI flag and interactive `[8]` menu option calling `tg_announce.py` to publish newly generated voucher codes straight to `@HerGramMod`.

## Release Checklist

1. Ensure no credentials exist in repo (`tools/badge_admin_secret.json` and `tools/tg_secret.json` are gitignored; `APP_ID`/`APP_HASH` omitted from `patch/telegram_hooks.patch`).
2. Tag `v2.2` on `10dlz/HerGram`, upload `build/HerGram-2.2-arm64.apk` (`SHA-256: 1c59e825c519ad988136bb7ed231583cfe8b3ea1f6e5736eab63647a9a7f7977`) to GitHub Release `v2.2`.
3. Update Firebase RTDB `/hergram/version.json`, HerStore catalog (`10dlz/HerMax` `herstore/`), deploy `herstore.pages.dev`, and trigger `.github/workflows/tg-channel-announce.yml` -> `@HerGramMod`.
