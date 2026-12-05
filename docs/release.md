# HerGram v2.3.1 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifact

- **File**: `build/HerGram-2.3.1-arm64.apk`
- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.3.1` (`versionName=13.1.1`, `versionCode=72379`, `compileSdk=36`, `targetSdk=36`)
- **ABI**: `arm64-v8a` (lightweight arm64 build)
- **Size**: `39,707,693` bytes (`37.87 MB`)
- **SHA-256**: `ea3e1991d13c60bfa27753372af4319b02a367b98b13af1b23990c0fec6fb655`
- **Signature (`apksigner verify`)**: Valid (`v1` + `v2`, 1 signer)

## Highlights for Site / Release Post

- **Real Google Material You 3 Expressive Overhaul (`HerTheme`, `HerDesign`, `HerM3Views`, `ui/*`)**: Rebuilt all 6 HerGram Studio screens from scratch with clean tonal surfaces, spring-animated switches/sliders/segmented controls, zero emojis, zero raw white `AlertDialog` popups, and zero bottom plaque.
- **All Colors + White / Dark / AMOLED + Theme Studio (`HerAppearanceActivity`)**: Added Auto / Light (White) / Tonal Dark / AMOLED `#000000` surface modes, 14 Material You 3 palettes, full 360° interactive HSV color picker, custom HEX input, Android 12+ Monet, 3 contrast tiers, interactive live preview card with morphing avatar & draggable mini dock, smooth sliders for bubble radius (`2–26 dp`) & chat font (`12–22 sp`), and shareable `HGTHEME:...` preset export/import.
- **1:1 iPhone iOS 26 Liquid Glass Bottom Panel & Bug Fixes (`HerGlassLens`, `MainTabsLayout`, `MainTabsActivity`, `GlassTabView`)**: Clean frosted capsule at rest (no permanent rainbow ring), velocity-driven convex liquid droplet with `1.125×` optical zoom, refraction parallax, subtle Fresnel dispersion only in motion, pixel-smooth ViewPager swipe tracking, instant horizontal finger scrub, fixed double-click & tab-jumping bugs, plus 4 bar styles (`iOS 26`, `M3 Pill`, `Без плашки`, `Сток`), `hideBottomFade` (removes bottom blurred gradient plaque), and `compactTabs` (icons-only mode).
- **12 Material You Avatar Shapes & Stability Fixes (`HerAvatarKit`, `AvatarDrawable`, `ImageReceiver`, `HerStreaks`)**: Added 12 expressive silhouettes (Wave 12, Clover 4, Cookie 7, Flower 9, Arch M3, Soft Burst, etc.) and fixed avatar clipping across all chat lists, headers, and profiles; moved `HerStreaks` SQLite queries off the UI thread; removed dead `musicTab` toggle & launch banner spam.
- **New Chat Comfort Features (`StoriesController`, `ChatActivity`, `ChatMessageCell`)**: Added Hide Stories bar (`hideStories`), Disable pull-up next channel (`disableNextChannel`), and Exact seconds in message timestamps (`showSeconds`).

## Release Checklist

1. Ensure no credentials exist in repo (`tools/badge_admin_secret.json` and `tools/tg_secret.json` are gitignored; `APP_ID`/`APP_HASH` scrubbed from `patch/telegram_hooks.patch`).
2. Tag `v2.3.1` on `10dlz/HerGram`, upload `build/HerGram-2.3.1-arm64.apk` (`SHA-256: ea3e1991d13c60bfa27753372af4319b02a367b98b13af1b23990c0fec6fb655`) to GitHub Release `v2.3.1`.
3. Update Firebase RTDB `/hergram/version.json`, HerStore catalog (`10dlz/HerMax` `herstore/`), deploy `herstore.pages.dev`, and trigger `.github/workflows/tg-channel-announce.yml` -> `@HerGramMod`.
