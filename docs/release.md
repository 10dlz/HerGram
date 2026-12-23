# HerGram v2.4.2 Release Notes & Publishing Manifest

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.  
SPDX-License-Identifier: `LicenseRef-HerGram-AllRightsReserved-ReadOnly`

---

## Verified Build Artifacts

- **Package ID**: `xyz.dlz10.hergram`
- **Application Label**: `HerGram`
- **Version**: HerGram `2.4.2` (`versionName=13.1.1`, `compileSdk=36`, `targetSdk=36`)
- **Signer (`apksigner verify`)**: Valid (`v1` + `v2` + `v3`, 1 signer — `CN=dlz10, OU=HerGram, O=HerMax Studio, L=Moscow, ST=Moscow, C=RU`)

| Build | File | ABI | versionCode | Size | SHA-256 |
|---|---|---|---|---|---|
| **Universal (All devices)** | `build/HerGram-2.4.2-universal.apk` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | `72400` | `71,048,961` bytes | `972bf067c3225ae5c5f64162cf045fee7efc5443674b56b6ae726544618ef7a4` |
| **64-bit (`arm64-v8a`)** | `build/HerGram-2.4.2-arm64.apk` | `arm64-v8a` | `72409` | `39,709,990` bytes | `4980c382596e21d3c51deacc1170158ecb1c348ab679d6cd89196e5f1c587445` |
| **32-bit (`armeabi-v7a`)** | `build/HerGram-2.4.2-arm32.apk` | `armeabi-v7a` | `72401` | `38,530,346` bytes | `355aa6ab4c2f272a2a0769be42655b706d725b0a6ac8752a4d5556c504dcfc77` |

## What's New in v2.4.2

- **HerStore-Style Launcher Icon (`res/`, `assets/icons/`)**: Replaced the `H` emblem icon with the new dark HerStore-matching launcher icon (`#1D1A24` background, `#F3ECFF` 12-lobe Material You 3 wave seal, `#4D2F8B` paper plane) + updated Android 13+ `<monochrome>` adaptive emblem and multi-DPI legacy icons (`mdpi`–`xxxhdpi`).
- **In-App Brand Crest (`HerDesign.GLYPH_PLANE`, `HerStudioActivity`, `HerChannelInvite`)**: Added `GLYPH_PLANE` and switched HerGram Studio's hero badge and welcome onboarding banner to the matching paper-plane crest.
- **HerStore Domain Migration (`herstore.fun`)**: Updated `HerBrand.STORE_URL`, badge redeem links, announcement tooling, and release links to `https://herstore.fun` while keeping Cloudflare proxy fallback compatibility.
