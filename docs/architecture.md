# HerGram Architecture (`xyz.dlz10.hergram`)

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Repository Layout

- `src/xyz/dlz10/hergram/` — 23 clean-room proprietary Java classes written from scratch for HerGram v2.2.
- `patch/telegram_hooks.patch` — minimal scrubbed integration diff against upstream `DrKLO/Telegram` commit `3de37c8cfb039452be7398909461da6288babf15` (with private API credentials scrubbed).
- `res/` — first-party HerMax adaptive launcher icons, scalloped monochrome emblem, and vector drawables (`hergram_*.xml`).
- `assets/cats/` — 4 bundled WebP kitty mascot easter eggs (`kitty_h_dark.webp`, `kitty_h_lavender.webp`, `kitty_send_purple.webp`, `kitty_music_purple.webp`).
- `assets/icons/` — vector SVG & 1024 px source renders of the HerMax scalloped `H` icon.
- `tools/badge_admin.py` & `tools/badges_pc.bat` — PC HTTPS admin, ECDSA P-256 voucher code generator CLI (`docs/badges.md`), & direct `@HerGramMod` drop broadcaster.
- `build/HerGram-2.2-arm64.apk` — release-signed lightweight `arm64-v8a` APK (`xyz.dlz10.hergram`).

## Core Modules (`xyz.dlz10.hergram`)

| Class | Role | Upstream Hook Target |
|---|---|---|
| `HerBrand` | Package ID, Firebase RTDB / HerStore endpoints, `@HerDlz10`, `@dlz10` constants | Referenced across mod UI & sync classes |
| `HerPrefs` | Local SharedPreferences configuration store | Referenced across hooks and settings |
| `HerDesign` | 28 vector badge glyphs, 4 crest shapes (`Scallop/Shield/Hex/Diamond`), palettes | Used by UI hubs, badges, avatars |
| `HerTheme` | 10+ preset seeds, custom HEX seed, bubble tint levels & Android 12+ Monet | `Theme.getColor` |
| `HerGlassLens` | iOS 26 Liquid Glass spring pill lens, vertical droplet bulge, optical zoom & chromatic `SweepGradient` rim | `MainTabsLayout`, `MainTabsActivity` |
| `HerAvatarKit` | 8 custom avatar silhouettes (Circle / Squircle / Scallop / Pill / Hex / Crystal / Heart / Star) | `ImageReceiver`, `AvatarDrawable` |
| `HerCloudBadges` | Firebase RTDB badge & ECDSA-verified voucher redemption engine, multi-badge spans, chat/channel ID normalization | `ApplicationLoader`, `DialogsActivity`, `DialogCell`, `ChatAvatarContainer`, `ChatMessageCell`, `ProfileActivity`, `UserCell`, `LaunchActivity`, `Browser` |
| `HerProfileCloud` | Firebase RTDB banner image + gradient name sync & drawer (`hergram/users/$uid`) | `ProfileActivity` (`TopView` & `updateProfileData`) |
| `HerAntiDelete` | Intercepts remote deletions, caches `deletedLayerPaint` for desaturated gray bubbles + `удалено · ` label & 500-message persistent archive dialog (`hergram_deleted_log.json`) | `MessagesController`, `ChatMessageCell`, `DialogsActivity` |
| `HerEditHistory` | Logs pre-edit revisions locally, animated sheet with word-level LCS diff, menu revision count & smooth 420ms morph | `MessagesController`, `ChatActivity`, `ChatMessageCell`, `ChatListItemAnimator` |
| `HerCleanLinks` | Strips tracking query parameters (`utm_*`, `fbclid`, `yclid`, etc.) | `Browser.openUrl` |
| `HerStreaks` | Daily chat activity streaks (`🔥`) and streak milestone sheet | `ChatActivity`, `ChatAvatarContainer`, `DialogCell` |
| `HerLyrics` | Lyrics lookup & modal reader sheet | `AudioPlayerAlert` |
| `HerPrivacy` | Phone/username masking, `FLAG_SECURE`, stealth read/typing/voice guards, sticker & call confirmation dialogs | `MessagesController`, `DialogsActivity`, `ChatActivityEnterView`, `LaunchActivity`, `SettingsActivity`, `ProfileActivity`, `ChatActivity` |
| `HerChannelInvite` | Soft prompt inviting users to official channel `https://t.me/HerDlz10` | `DialogsActivity.onResume` |
| `HerKittyVault` | Easter egg showcase for the 4 HerMax kitty mascots + procedural `AudioTrack` purr synth | `MainTabsActivity` (7x tap on Chats tab) & `HerStudioActivity` |
| `HerUpdater` | Fetches `version.json` & renders styled "What's New" changelog dialog with APK download button | `HerStudioActivity` |
| `ui/*` | 6 screens extending Telegram's `UniversalFragment` (`HerStudioActivity`, `HerAppearanceActivity`, `HerChatToolsActivity`, `HerProfileCloudActivity`, `HerBadgesActivity`, `HerPrivacyActivity`) | `SettingsActivity` |

## Upstream Boundary

Upstream Telegram Android (`DrKLO/Telegram`, `3de37c8cfb039452be7398909461da6288babf15`) remains governed by its own GPLv2 license outside this repository. Only original `@dlz10.xyz` modules, first-party artwork, minimal scrubbed integration patch, and tooling live here under `LicenseRef-HerGram-AllRightsReserved-ReadOnly`.
