/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

/**
 * Immutable branding, release metadata, and Firebase RTDB endpoints for HerGram.
 */
public final class HerBrand {

    public static final String APP_NAME = "HerGram";
    public static final String APP_VERSION = "2.0";
    public static final String AUTHOR_HANDLE = "@dlz10";
    public static final String AUTHOR_URL = "https://t.me/dlz10";
    public static final String CHANNEL_USERNAME = "HerDlz10";
    public static final String CHANNEL_HANDLE = "@HerDlz10";
    public static final String CHANNEL_URL = "https://t.me/HerDlz10";
    public static final String GITHUB_URL = "https://github.com/10dlz/HerGram";

    public static final String FIREBASE_RTDB_BASE =
            "https://hermax-app-default-rtdb.europe-west1.firebasedatabase.app/hergram";
    public static final String BADGES_ENDPOINT = FIREBASE_RTDB_BASE + "/badges.json";
    public static final String VERSION_ENDPOINT = FIREBASE_RTDB_BASE + "/version.json";

    public static String userProfileEndpoint(long uid) {
        return FIREBASE_RTDB_BASE + "/users/" + uid + ".json";
    }

    private HerBrand() {
    }
}
