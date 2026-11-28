# HerGram Architecture (`xyz.dlz10.hergram`)

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Repository Layout

- `src/xyz/dlz10/hergram/` — 22 clean-room proprietary Java classes written from scratch for HerGram v2.0.
- `patch/telegram_hooks.patch` — minimal 1180-line integration diff against upstream `DrKLO/Telegram` commit `3de37c8cfb039452be7398909461da6288babf15`.
- `res/` — first-party HerMax adaptive launcher icons, scalloped monochrome emblem, and vector drawables (`hergram_*.xml`).
- `assets/cats/` — 4 bundled WebP kitty mascot easter eggs (`kitty_h_dark.webp`, `kitty_h_lavender.webp`, `kitty_send_purple.webp`, `kitty_music_purple.webp`).
- `assets/icons/` — vector SVG & 1024 px source renders of the HerMax scalloped `H` icon.
- `tools/badge_admin.py` — Firebase RTDB CLI for granting/revoking cloud user badges (`docs/badges.md`).
- `build/HerGram-2.0-arm64.apk` — release-signed lightweight `arm64-v8a` APK (`xyz.dlz10.hergram`).

## Core Modules (`xyz.dlz10.hergram`)

| Class | Role | Upstream Hook Target |
|---|---|---|
| `HerBrand` | Package ID, endpoints, `@HerDlz10`, `@dlz10` constants | Referenced across mod UI & sync classes |
| `HerPrefs` | Local SharedPreferences configuration store | Referenced across hooks and settings |
| `HerDesign` | Scallop 12-lobe path geometry, Material You light/dark palettes | Used by UI hubs, badges, avatars |
| `HerTheme` | Dynamic color mapping (`#633FA8` violet seed / Android 12+ Monet) | `Theme.getColor` |
| `HerAvatarKit` | Custom avatar silhouette clipping (Circle / Squircle / 12-Wave Scallop / Pill) | `ImageReceiver`, `AvatarDrawable` |
| `HerCloudBadges` | Firebase RTDB badge sync (`hergram/badges.json`), cache & badge sheet | `ApplicationLoader`, `DialogsActivity`, `DialogCell`, `ChatMessageCell`, `ProfileActivity` |
| `HerProfileCloud` | Firebase RTDB banner image + gradient name sync & drawer (`hergram/users/$uid`) | `ProfileActivity` (`TopView` & `updateProfileData`) |
| `HerAntiDelete` | Intercepts remote deletions when enabled and keeps messages with `[Удалено]` marker | `MessagesController`, `ChatMessageCell` |
| `HerEditHistory` | Captures pre-edit message revisions locally and renders history sheet | `MessagesController`, `ChatActivity` |
| `HerCleanLinks` | Strips tracking query parameters (`utm_*`, `fbclid`, `yclid`, etc.) | `Browser.openUrl` |
| `HerStreaks` | Daily chat activity streaks (`🔥`) and streak milestone sheet | `ChatActivity`, `ChatAvatarContainer`, `DialogCell` |
| `HerLyrics` | Lyrics lookup & modal reader sheet | `AudioPlayerAlert` |
| `HerPrivacy` | Phone/username masking + `FLAG_SECURE` window lock for streaming | `LaunchActivity`, `SettingsActivity`, `ProfileActivity` |
| `HerChannelInvite` | Soft prompt inviting users to official channel `https://t.me/HerDlz10` | `DialogsActivity.onResume` |
| `HerKittyVault` | Easter egg showcase for the 4 HerMax kitty mascots + procedural `AudioTrack` purr synth | `MainTabsActivity` (7x tap on Chats tab) & `HerStudioActivity` |
| `HerUpdater` | Lightweight client version metadata check | `HerStudioActivity` |
| `ui/*` | 6 screens extending Telegram's `UniversalFragment` (`HerStudioActivity`, `HerAppearanceActivity`, `HerChatToolsActivity`, `HerProfileCloudActivity`, `HerBadgesActivity`, `HerPrivacyActivity`) | `SettingsActivity` |

## Upstream Boundary

Upstream Telegram Android (`DrKLO/Telegram`, `3de37c8cfb039452be7398909461da6288babf15`) remains governed by its own GPLv2 license outside this repository. Only original `@dlz10.xyz` modules, first-party artwork, minimal integration patch, and tooling live here under `LicenseRef-HerGram-AllRightsReserved-ReadOnly`.
