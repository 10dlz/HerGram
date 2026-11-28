/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Activity;
import android.view.WindowManager;

/**
 * Privacy & Streamer Mode helpers (phone/username masking + FLAG_SECURE screenshot blocker).
 */
public final class HerPrivacy {

    private HerPrivacy() {
    }

    public static String maskPhone(String phone) {
        if (!HerPrefs.streamerHidePhone() || phone == null || phone.isEmpty()) {
            return phone;
        }
        return "+•• ••• ••• ••••";
    }

    public static String maskUsername(String username) {
        if (!HerPrefs.streamerHideUsername() || username == null || username.isEmpty()) {
            return username;
        }
        return "@••••••••";
    }

    public static void syncWindowSecurity(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        if (HerPrefs.blockScreenshots()) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }
}
