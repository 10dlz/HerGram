# HerGram v2.4 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifacts

- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.4` (`versionName=13.1.1`, `compileSdk=36`, `targetSdk=36`)
- **Signer (`apksigner verify`)**: Valid (`v1` + `v2` + `v3`, 1 signer — `CN=dlz10, OU=HerGram, O=HerMax Studio, L=Moscow, ST=Moscow, C=RU`)

| Build | File | ABI | versionCode | Size | SHA-256 |
|---|---|---|---|---|---|
| **Universal (All devices)** | `build/HerGram-2.4-universal.apk` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | `72380` | `71,142,941` bytes | `f19be9c5a520c6415ca93513f097e2282af65e3aff59df659114474faffee563` |
| **64-bit (`arm64-v8a`)** | `build/HerGram-2.4-arm64.apk` | `arm64-v8a` | `72389` | `39,808,066` bytes | `ba9dc04a9ac53b80129921315f16f2f623fd86d3bf630e81cd23f1aa8c1fdf67` |
| **32-bit (`armeabi-v7a`)** | `build/HerGram-2.4-arm32.apk` | `armeabi-v7a` | `72381` | `38,624,326` bytes | `49c1b6a13f1dac2f4d0d3d4784cb5189e898746ec588884398099f281bd22284` |

## Highlights for Site / Release Post

- **Full Plugin System (`HerPlugins` + `HerPluginsActivity`)**: 8 built-in modules (Calculator `/calc`, Ciphers `/b64 /rot13 /hex /bin` + Auto-Decoder, Smart Macros `;;shrug` & `%date%/%rand%`, Text FX `/mock /rev /vapor /uwu /zalgo`, Live 8-Style Unicode Auto-Font, Clean Links+, Sponsored AdBlocker, Activity Tracker), no-code custom plugin creator (`replace` / `regex:` / `/command` / `prefix-suffix`), custom macro editor, shareable `HERPLUGIN:...` & `hergram://plugin?data=...` deep-links, and quick in-chat plugin launcher.
- **Unique Differentiating Features & Full Ghost Mode**: Channel/bot Sponsored AdBlocker (`noSponsoredAds`, on by default), Proximity Sensor Guard (`disableProximityPause`), Double-Tap Action Picker (`Reaction / Reply / Copy`), HD Photo Quality 95%, Silent Send Default, Jump to First Message in Chat, Toast on Remote Delete + Studio Live Analytics (`HerFocusTracker`), Message Details & Cipher Auto-Decoder (`HerMsgInspector`), One-Tap Full Ghost Mode (+ `ghostStories`), and Full Profile Backup (`HERBACKUP:...`).
- **32-bit, 64-bit & Universal Builds**: Multi-ABI release (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) with automatic ABI detection inside `HerUpdater`.

## Release Checklist

1. Ensure no credentials exist in repo (`tools/*_secret.json` and `*.jks` gitignored; `APP_ID`/`APP_HASH` scrubbed from `patch/telegram_hooks.patch`).
2. Tag `v2.4` on `10dlz/HerGram`, upload all 3 verified APKs to GitHub Release `v2.4`, and publish (`draft=false`).
3. Update Firebase RTDB `/hergram/version.json`, HerStore catalog (`10dlz/HerMax` `herstore/`), deploy `herstore.pages.dev`, and verify `.github/workflows/tg-channel-announce.yml` -> `@HerGramMod`.
