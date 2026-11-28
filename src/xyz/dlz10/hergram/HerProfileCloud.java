/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Firebase RTDB Cloud Profile synchronization (custom header banner + dual-color gradient name).
 */
public final class HerProfileCloud {

    public interface Callback<T> {
        void onResult(T value);
    }

    public static final class UserRecord {
        public final long uid;
        public final Bitmap banner;
        public final int[] gradient;
        public final long updatedAt;

        UserRecord(long uid, Bitmap banner, int[] gradient, long updatedAt) {
            this.uid = uid;
            this.banner = banner;
            this.gradient = gradient;
            this.updatedAt = updatedAt;
        }
    }

    private static final long CACHE_TTL_MS = 5 * 60 * 1000L;
    private static final ConcurrentHashMap<Long, UserRecord> CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, Long> FETCHED_AT = new ConcurrentHashMap<>();

    private HerProfileCloud() {
    }

    public static UserRecord getCached(long uid) {
        return uid > 0 ? CACHE.get(uid) : null;
    }

    public static void fetchUser(long uid, Callback<UserRecord> cb) {
        if (uid <= 0) {
            if (cb != null) cb.onResult(null);
            return;
        }
        Long at = FETCHED_AT.get(uid);
        UserRecord existing = CACHE.get(uid);
        if (existing != null && at != null && System.currentTimeMillis() - at < CACHE_TTL_MS) {
            if (cb != null) cb.onResult(existing);
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            UserRecord result = existing;
            try {
                byte[] body = request("GET", HerBrand.userProfileEndpoint(uid), null);
                FETCHED_AT.put(uid, System.currentTimeMillis());
                if (body != null) {
                    String raw = new String(body, StandardCharsets.UTF_8).trim();
                    if (!TextUtils.isEmpty(raw) && !"null".equals(raw)) {
                        JSONObject json = new JSONObject(raw);
                        Bitmap bmp = null;
                        String b64 = json.optString("b64", "");
                        if (!b64.isEmpty()) {
                            byte[] img = Base64.decode(b64, Base64.DEFAULT);
                            BitmapFactory.Options opts = new BitmapFactory.Options();
                            opts.inSampleSize = 2;
                            bmp = BitmapFactory.decodeByteArray(img, 0, img.length, opts);
                        }
                        int[] grad = null;
                        JSONArray arr = json.optJSONArray("gradient");
                        if (arr != null && arr.length() >= 2) {
                            int c1 = parseHex(arr.optString(0), 0);
                            int c2 = parseHex(arr.optString(1), 0);
                            if (c1 != 0 && c2 != 0) {
                                grad = new int[]{c1, c2};
                            }
                        }
                        result = new UserRecord(uid, bmp, grad, json.optLong("t", 0L));
                        CACHE.put(uid, result);
                    }
                }
            } catch (Throwable ignored) {
            }
            UserRecord finalRes = result;
            if (cb != null) {
                AndroidUtilities.runOnUIThread(() -> cb.onResult(finalRes));
            }
        });
    }

    public static void saveBanner(Uri pictureUri, Callback<Boolean> done) {
        long uid = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        if (uid <= 0 || pictureUri == null) {
            if (done != null) AndroidUtilities.runOnUIThread(() -> done.onResult(false));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            try {
                String b64 = compressBanner(pictureUri);
                if (b64 != null) {
                    long sec = System.currentTimeMillis() / 1000L;
                    JSONObject patch = new JSONObject();
                    patch.put("u", uid);
                    patch.put("t", sec);
                    patch.put("banner", sec);
                    patch.put("b64", b64);
                    ok = request("PATCH", HerBrand.userProfileEndpoint(uid), patch.toString().getBytes(StandardCharsets.UTF_8)) != null;
                    if (ok) {
                        FETCHED_AT.remove(uid);
                    }
                }
            } catch (Throwable ignored) {
            }
            boolean res = ok;
            if (done != null) AndroidUtilities.runOnUIThread(() -> done.onResult(res));
        });
    }

    public static void clearBanner(Callback<Boolean> done) {
        long uid = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        if (uid <= 0) {
            if (done != null) AndroidUtilities.runOnUIThread(() -> done.onResult(false));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            try {
                JSONObject patch = new JSONObject();
                patch.put("u", uid);
                patch.put("t", System.currentTimeMillis() / 1000L);
                patch.put("banner", 0);
                patch.put("b64", "");
                ok = request("PATCH", HerBrand.userProfileEndpoint(uid), patch.toString().getBytes(StandardCharsets.UTF_8)) != null;
                if (ok) {
                    CACHE.remove(uid);
                    FETCHED_AT.remove(uid);
                }
            } catch (Throwable ignored) {
            }
            boolean res = ok;
            if (done != null) AndroidUtilities.runOnUIThread(() -> done.onResult(res));
        });
    }

    public static void saveGradient(int color1, int color2, Callback<Boolean> done) {
        long uid = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        if (uid <= 0) {
            if (done != null) AndroidUtilities.runOnUIThread(() -> done.onResult(false));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            try {
                JSONObject patch = new JSONObject();
                patch.put("u", uid);
                patch.put("t", System.currentTimeMillis() / 1000L);
                JSONArray arr = new JSONArray();
                if (color1 != 0 && color2 != 0) {
                    arr.put(String.format("%06X", color1 & 0xFFFFFF));
                    arr.put(String.format("%06X", color2 & 0xFFFFFF));
                }
                patch.put("gradient", arr);
                ok = request("PATCH", HerBrand.userProfileEndpoint(uid), patch.toString().getBytes(StandardCharsets.UTF_8)) != null;
                if (ok) {
                    FETCHED_AT.remove(uid);
                }
            } catch (Throwable ignored) {
            }
            boolean res = ok;
            if (done != null) AndroidUtilities.runOnUIThread(() -> done.onResult(res));
        });
    }

    private static String compressBanner(Uri uri) {
        try (InputStream in = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            Bitmap raw = BitmapFactory.decodeStream(in);
            if (raw == null) return null;
            int maxW = 900;
            Bitmap scaled = raw.getWidth() > maxW
                    ? Bitmap.createScaledBitmap(raw, maxW, Math.max(1, raw.getHeight() * maxW / raw.getWidth()), true)
                    : raw;
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 76, bos);
            if (scaled != raw) scaled.recycle();
            raw.recycle();
            return Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int parseHex(String hex, int fallback) {
        try {
            String s = hex.trim().replace("#", "");
            if (s.length() == 6) s = "FF" + s;
            return (int) Long.parseLong(s, 16);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static byte[] request(String method, String urlStr, byte[] payload) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(12_000);
            conn.setRequestProperty("Accept", "application/json");
            if (payload != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload);
                }
            }
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                try (InputStream in = conn.getInputStream()) {
                    while ((n = in.read(buf)) >= 0) bos.write(buf, 0, n);
                }
                conn.disconnect();
                return bos.toByteArray();
            }
            conn.disconnect();
        } catch (Throwable ignored) {
        }
        return null;
    }
}
