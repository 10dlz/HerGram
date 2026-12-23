/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.net.Uri;

/**
 * Immutable branding, release metadata, and Firebase RTDB endpoints for HerGram.
 */
public final class HerBrand {

    public static final String APP_NAME = "HerGram";
    public static final String APP_VERSION = "2.4.2";
    public static final String AUTHOR_HANDLE = "@HerDlz";
    public static final String AUTHOR_URL = "https://t.me/HerDlz";
    public static final String CHANNEL_USERNAME = "HerDlz10";
    public static final String CHANNEL_HANDLE = "@HerDlz10";
    public static final String CHANNEL_URL = "https://t.me/HerDlz10";
    public static final String STORE_URL = "https://herstore.fun";
    public static final String BADGE_REDEEM_WEB_PREFIX = STORE_URL + "/#hergram-code=";
    public static final String GITHUB_URL = "https://github.com/10dlz/HerGram";

    public static final String FIREBASE_RTDB_BASE =
            "https://hermax-app-default-rtdb.europe-west1.firebasedatabase.app/hergram";
    public static final String PROXY_BADGES_ENDPOINT = "https://herstore.pages.dev/api/hergram-badges";
    public static final String BADGES_ENDPOINT = FIREBASE_RTDB_BASE + "/badges.json";
    public static final String VMETA_ENDPOINT = FIREBASE_RTDB_BASE + "/vmeta.json";
    public static final String VCLAIMS_ENDPOINT = FIREBASE_RTDB_BASE + "/vclaims.json";
    public static final String VERSION_ENDPOINT = FIREBASE_RTDB_BASE + "/version.json";
    public static final String PLUGINS_ENDPOINT = FIREBASE_RTDB_BASE + "/plugins.json";

    public static String userProfileEndpoint(long uid) {
        return FIREBASE_RTDB_BASE + "/users/" + uid + ".json";
    }

    public static String codeEndpoint(String code) {
        return FIREBASE_RTDB_BASE + "/codes/" + Uri.encode(code) + ".json";
    }

    public static String voucherClaimsSlotEndpoint(String cid, int slot) {
        return FIREBASE_RTDB_BASE + "/vclaims/" + Uri.encode(cid) + "/s/" + slot + ".json";
    }

    public static String voucherProofSlotEndpoint(String cid, int slot) {
        return FIREBASE_RTDB_BASE + "/vproofs/" + Uri.encode(cid) + "/" + slot + ".json";
    }

    private HerBrand() {
    }
}
