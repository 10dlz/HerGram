/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.text.TextUtils;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.Utilities;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Checks Firebase RTDB /hergram/version.json for new releases by @dlz10.
 */
public final class HerUpdater {

    public interface OnResult {
        void onChecked(ReleaseInfo info);
    }

    public static final class ReleaseInfo {
        public final String version;
        public final String about;
        public final String apkUrl;
        public final boolean newer;

        ReleaseInfo(String version, String about, String apkUrl, boolean newer) {
            this.version = version;
            this.about = about;
            this.apkUrl = apkUrl;
            this.newer = newer;
        }
    }

    private HerUpdater() {
    }

    public static void checkNow(OnResult callback) {
        Utilities.globalQueue.postRunnable(() -> {
            ReleaseInfo info = null;
            try {
                String raw = fetchUrl(HerBrand.VERSION_ENDPOINT);
                JSONObject o = null;
                if (!TextUtils.isEmpty(raw) && !"null".equals(raw)) {
                    o = new JSONObject(raw);
                } else {
                    String proxyRaw = fetchUrl(HerBrand.PROXY_BADGES_ENDPOINT + "?action=version");
                    if (!TextUtils.isEmpty(proxyRaw)) {
                        JSONObject wrap = new JSONObject(proxyRaw);
                        if (wrap.optBoolean("ok", false)) {
                            o = wrap.optJSONObject("version");
                        }
                    }
                }
                if (o != null) {
                    String ver = o.optString("version", HerBrand.APP_VERSION);
                    String lang = "";
                    try {
                        lang = LocaleController.getInstance().getCurrentLocale().getLanguage();
                    } catch (Throwable ignored) {
                    }
                    String about = "ru".equalsIgnoreCase(lang) && o.has("about_ru")
                            ? o.optString("about_ru")
                            : o.optString("about", "");
                    String apk = o.optString("apk", HerBrand.CHANNEL_URL);
                    info = new ReleaseInfo(ver, about, apk, compareVersions(ver, HerBrand.APP_VERSION) > 0);
                }
            } catch (Throwable ignored) {
            }
            ReleaseInfo finalInfo = info;
            if (callback != null) {
                AndroidUtilities.runOnUIThread(() -> callback.onChecked(finalInfo));
            }
        });
    }

    private static String fetchUrl(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10_000);
            conn.setRequestProperty("User-Agent", "HerGram/" + HerBrand.APP_VERSION);
            if (conn.getResponseCode() != 200) {
                return null;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int n;
            try (InputStream in = conn.getInputStream()) {
                while ((n = in.read(buf)) >= 0) bos.write(buf, 0, n);
            }
            return bos.toString("UTF-8").trim();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.replaceAll("[^0-9.]", "").split("\\.");
        String[] pb = b.replaceAll("[^0-9.]", "").split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length && !pa[i].isEmpty() ? Integer.parseInt(pa[i]) : 0;
            int vb = i < pb.length && !pb[i].isEmpty() ? Integer.parseInt(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }
}
