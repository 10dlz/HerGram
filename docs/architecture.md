# HerGram Architecture (`xyz.dlz10.hergram`)

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Repository Layout

- `src/xyz/dlz10/hergram/` — 28 clean-room proprietary Java classes written from scratch for HerGram v2.4.
- `patch/telegram_hooks.patch` — minimal scrubbed integration diff against upstream `DrKLO/Telegram` commit `3de37c8cfb039452be7398909461da6288babf15` (with private API credentials scrubbed).
- `res/` — first-party HerMax adaptive launcher icons, scalloped monochrome emblem, and vector drawables (`hergram_*.xml`).
- `assets/cats/` — 4 bundled WebP kitty mascot easter eggs (`kitty_h_dark.webp`, `kitty_h_lavender.webp`, `kitty_send_purple.webp`, `kitty_music_purple.webp`).
- `assets/icons/` — vector SVG & 1024 px source renders of the HerMax scalloped `H` icon.
- `tools/badge_admin.py` & `tools/badges_pc.bat` — PC HTTPS admin, ECDSA P-256 voucher code generator CLI (`docs/badges.md`), & direct `@HerGramMod` drop broadcaster.
- `build/HerGram-2.4-{arm64,arm32,universal}.apk` — release-signed APKs (`arm64-v8a`, `armeabi-v7a`, and Universal 4-ABI) for `xyz.dlz10.hergram`.

## Core Modules (`xyz.dlz10.hergram`)

| Class | Role | Upstream Hook Target |
|---|---|---|
| `HerBrand` | Package ID, Firebase RTDB / HerStore endpoints, `@HerGramMod`, `@dlz10` constants | Referenced across mod UI & sync classes |
| `HerPrefs` | Local SharedPreferences configuration store (surface modes, contrast, 12 avatar shapes, 4 nav bar styles, hideBottomFade, compactTabs, hideStories, disableNextChannel, showSeconds) | Referenced across hooks and settings |
| `HerTheme` | Full Material You 3 HSL Tonal Palette Engine (`TonalScheme`), White/Dark/AMOLED/Auto modes, 14 seeds, 360° HSV/HEX, Monet, live Telegram theme reload, `HGTHEME:...` preset export/import | `Theme.getColor` |
| `HerDesign` | Dynamic Material You 3 tonal palette bridge (`palette()`), 28 vector badge glyphs, wave/scallop/arch/soft-burst geometry generators | Used by UI hubs, badges, avatars |
| `HerGlassLens` | 1:1 iPhone iOS 26 Liquid Glass droplet engine (quiet frosted rest pill, velocity squash & stretch, optical zoom `1.125×`, refraction parallax, subtle Fresnel dispersion in motion, ViewPager tracking, M3 Pill & Minimal styles) | `MainTabsLayout`, `MainTabsActivity`, `GlassTabView` |
| `HerAvatarKit` | 12 Material You 3 Expressive avatar silhouettes (Circle / Squircle / Wave 12 / Card / Hex / Crystal / Heart / Soft Burst / Clover 4 / Cookie 7 / Flower 9 / Arch) | `ImageReceiver`, `AvatarDrawable` |
| `HerCloudBadges` | Firebase RTDB badge & ECDSA-verified voucher redemption engine, multi-badge spans, chat/channel ID normalization | `ApplicationLoader`, `DialogsActivity`, `DialogCell`, `ChatAvatarContainer`, `ChatMessageCell`, `ProfileActivity`, `UserCell`, `LaunchActivity`, `Browser` |
| `HerProfileCloud` | Firebase RTDB banner image + gradient name sync & drawer (`hergram/users/$uid`) | `ProfileActivity` (`TopView` & `updateProfileData`) |
| `HerAntiDelete` | Intercepts remote deletions, caches `deletedLayerPaint` for desaturated gray bubbles + `удалено · ` label & 500-message persistent archive dialog (`hergram_deleted_log.json`) | `MessagesController`, `ChatMessageCell`, `DialogsActivity` |
| `HerEditHistory` | Logs pre-edit revisions locally, animated sheet with word-level LCS diff, menu revision count & smooth 420ms morph | `MessagesController`, `ChatActivity`, `ChatMessageCell`, `ChatListItemAnimator` |
| `HerCleanLinks` | Strips tracking query parameters (`utm_*`, `fbclid`, `yclid`, etc.) | `Browser.openUrl` |
| `HerStreaks` | Async `storageQueue`-backed daily chat activity streaks (zero UI-thread SQLite stalls) | `ChatActivity`, `ChatAvatarContainer`, `DialogCell` |
| `HerLyrics` | Lyrics lookup & modal reader sheet | `AudioPlayerAlert` |
| `HerPrivacy` | Phone/username masking, `FLAG_SECURE`, stealth read/typing/voice guards, sticker & call confirmation dialogs | `MessagesController`, `DialogsActivity`, `ChatActivityEnterView`, `LaunchActivity`, `SettingsActivity`, `ProfileActivity`, `ChatActivity` |
| `HerChannelInvite` | Optional channel prompt (respects `disableWelcomeBanner`) | `DialogsActivity.onResume` |
| `HerKittyVault` | Easter egg showcase for the 4 HerMax kitty mascots + procedural `AudioTrack` purr synth | `MainTabsActivity` (7x tap on Chats tab) & `HerStudioActivity` |
| `HerUpdater` | Fetches `version.json`, detects CPU ABI (`arm64` / `arm32` / `universal`), & renders styled "What's New" changelog dialog | `HerStudioActivity` |
| `HerPlugins` | Plugin engine with 8 built-ins, math evaluator, 7 Unicode font maps, ciphers/decoders, `;;macros`, custom rules & `HERPLUGIN:` codes | `ApplicationLoader`, `ChatActivityEnterView`, `ChatActivity`, `LaunchActivity` |
| `HerMsgInspector` | Message inspection sheet with metadata & auto-decoding of ciphered text | `ChatActivity` message menu (`OPTION_HERGRAM_DETAILS`) |
| `HerFocusTracker` | Privacy-first local daily activity & trigger counter (`sent`, `deleted`, `plugins`, `minutes`) | `LaunchActivity`, `ChatActivityEnterView`, `HerAntiDelete`, `HerPlugins` |
| `ui/HerM3Views` | Material You 3 Expressive UI kit (`BaseM3Fragment` with zero bottom plaque, `M3Switch`, `M3SegmentedBar`, `M3SliderRow`, `M3HueBar`, tonal M3 dialogs) | Foundation for all 7 HerGram screens |
| `ui/*` | 7 screens extending `HerM3Views.BaseM3Fragment` (`HerStudioActivity`, `HerPluginsActivity`, `HerAppearanceActivity`, `HerChatToolsActivity`, `HerProfileCloudActivity`, `HerBadgesActivity`, `HerPrivacyActivity`) | `SettingsActivity`, `DialogsActivity`, `HerStudioActivity` |

## Upstream Boundary

Upstream Telegram Android (`DrKLO/Telegram`, `3de37c8cfb039452be7398909461da6288babf15`) remains governed by its own GPLv2 license outside this repository. Only original `@dlz10.xyz` modules, first-party artwork, minimal scrubbed integration patch, and tooling live here under `LicenseRef-HerGram-AllRightsReserved-ReadOnly`.
