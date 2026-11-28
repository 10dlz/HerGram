/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.net.Uri;
import android.text.TextUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Removes tracking & analytics parameters (utm_*, fbclid, gclid, igsh, si, yclid) cleanly from URLs.
 */
public final class HerCleanLinks {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "dclid", "yclid", "ymclid", "mc_cid", "mc_eid",
            "igshid", "igsh", "si", "ref_src", "ref_url", "spm", "_hsenc", "_hsmi"
    ));

    private HerCleanLinks() {
    }

    public static String clean(String url) {
        if (!HerPrefs.cleanShareLinks() || TextUtils.isEmpty(url)) {
            return url;
        }
        try {
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                return url;
            }
            Set<String> names = uri.getQueryParameterNames();
            if (names == null || names.isEmpty()) {
                return url;
            }
            boolean dirty = false;
            for (String n : names) {
                if (isTracker(n)) {
                    dirty = true;
                    break;
                }
            }
            if (!dirty) {
                return url;
            }
            Uri.Builder out = uri.buildUpon().clearQuery();
            for (String n : names) {
                if (!isTracker(n)) {
                    for (String val : uri.getQueryParameters(n)) {
                        out.appendQueryParameter(n, val);
                    }
                }
            }
            return out.build().toString();
        } catch (Throwable ignored) {
            return url;
        }
    }

    private static boolean isTracker(String key) {
        if (key == null) return false;
        String lower = key.toLowerCase();
        return lower.startsWith("utm_") || TRACKING_PARAMS.contains(lower);
    }
}
