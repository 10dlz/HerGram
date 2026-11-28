/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.LayoutHelper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Automatic Firebase RTDB Cloud Badge synchronization engine.
 * Badges issued by @dlz10 are cached locally and refreshed automatically in background.
 */
public final class HerCloudBadges {

    public static final class Badge {
        public final long peerId;
        public final String preset;
        public final String title;
        public final String titleRu;
        public final String about;
        public final String aboutRu;
        public final int color;
        public final String url;

        public Badge(long peerId, String preset, String title, String titleRu, String about, String aboutRu, int color, String url) {
            this.peerId = peerId;
            this.preset = preset;
            this.title = title;
            this.titleRu = titleRu;
            this.about = about;
            this.aboutRu = aboutRu;
            this.color = color;
            this.url = url;
        }

        public String displayTitle() {
            if (isRu() && !TextUtils.isEmpty(titleRu)) return titleRu;
            return !TextUtils.isEmpty(title) ? title : "HerGram Badge";
        }

        public String displayAbout() {
            if (isRu() && !TextUtils.isEmpty(aboutRu)) return aboutRu;
            return !TextUtils.isEmpty(about) ? about : "Выдан разработчиком @dlz10";
        }

        public int glyphType() {
            if (preset == null) return HerDesign.GLYPH_H;
            switch (preset.toLowerCase(Locale.ROOT)) {
                case "dev": return HerDesign.GLYPH_DEV;
                case "verified": return HerDesign.GLYPH_VERIFIED;
                case "flame": return HerDesign.GLYPH_FLAME;
                case "music": return HerDesign.GLYPH_MUSIC;
                case "kitty": return HerDesign.GLYPH_KITTY;
                case "star": return HerDesign.GLYPH_STAR;
                default: return HerDesign.GLYPH_H;
            }
        }
    }

    private static final long SYNC_INTERVAL_MS = 5 * 60 * 1000L;
    private static final String CACHE_FILE = "hergram_cloud_badges_v2.json";

    private static volatile Map<Long, List<Badge>> byPeer = Collections.emptyMap();
    private static volatile List<Badge> allList = Collections.emptyList();
    private static volatile long lastSyncAt;
    private static volatile boolean diskLoaded;
    private static final AtomicBoolean syncing = new AtomicBoolean(false);

    private HerCloudBadges() {
    }

    public static void ensureSynced() {
        loadFromDiskIfNeeded();
        long now = System.currentTimeMillis();
        if (now - lastSyncAt > SYNC_INTERVAL_MS) {
            syncNow(null);
        }
    }

    public static void syncNow(Runnable onUiDone) {
        if (!syncing.compareAndSet(false, true)) {
            if (onUiDone != null) AndroidUtilities.runOnUIThread(onUiDone);
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(HerBrand.BADGES_ENDPOINT).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10_000);
                conn.setReadTimeout(12_000);
                conn.setRequestProperty("Accept", "application/json");
                if (conn.getResponseCode() == 200) {
                    String raw = readAll(conn.getInputStream()).trim();
                    parseAndApply(raw, true);
                    lastSyncAt = System.currentTimeMillis();
                }
                conn.disconnect();
            } catch (Throwable ignored) {
            } finally {
                syncing.set(false);
                if (onUiDone != null) {
                    AndroidUtilities.runOnUIThread(onUiDone);
                }
                AndroidUtilities.runOnUIThread(() -> {
                    for (int a = 0; a < 4; a++) {
                        NotificationCenter.getInstance(a).postNotificationName(NotificationCenter.dialogsNeedReload);
                    }
                });
            }
        });
    }

    private static void loadFromDiskIfNeeded() {
        if (diskLoaded) return;
        diskLoaded = true;
        try {
            File f = new File(ApplicationLoader.applicationContext.getFilesDir(), CACHE_FILE);
            if (f.exists()) {
                try (FileInputStream in = new FileInputStream(f)) {
                    parseAndApply(readAll(in), false);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void parseAndApply(String raw, boolean persist) {
        List<Badge> parsed = new ArrayList<>();
        try {
            if (!TextUtils.isEmpty(raw) && !"null".equalsIgnoreCase(raw)) {
                if (raw.startsWith("[")) {
                    JSONArray arr = new JSONArray(raw);
                    for (int i = 0; i < arr.length(); i++) {
                        addObjIfValid(parsed, arr.optJSONObject(i), 0L);
                    }
                } else if (raw.startsWith("{")) {
                    JSONObject obj = new JSONObject(raw);
                    Iterator<String> keys = obj.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        long fallbackPeer = parseLongSafe(key, 0L);
                        Object val = obj.opt(key);
                        if (val instanceof JSONObject) {
                            addObjIfValid(parsed, (JSONObject) val, fallbackPeer);
                        } else if (val instanceof JSONArray) {
                            JSONArray sub = (JSONArray) val;
                            for (int i = 0; i < sub.length(); i++) {
                                addObjIfValid(parsed, sub.optJSONObject(i), fallbackPeer);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            return;
        }
        Map<Long, List<Badge>> map = new HashMap<>();
        for (Badge b : parsed) {
            List<Badge> list = map.get(b.peerId);
            if (list == null) {
                list = new ArrayList<>();
                map.put(b.peerId, list);
            }
            list.add(b);
        }
        allList = Collections.unmodifiableList(parsed);
        byPeer = Collections.unmodifiableMap(map);
        if (persist) {
            try {
                File f = new File(ApplicationLoader.applicationContext.getFilesDir(), CACHE_FILE);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(raw.getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void addObjIfValid(List<Badge> out, JSONObject obj, long fallbackPeer) {
        if (obj == null) return;
        long peer = obj.has("peer") ? obj.optLong("peer", fallbackPeer) : fallbackPeer;
        if (peer == 0L) return;
        String preset = obj.optString("preset", "h");
        String title = obj.optString("title", "");
        String titleRu = obj.optString("title_ru", "");
        String about = obj.optString("about", "");
        String aboutRu = obj.optString("about_ru", "");
        int color = parseColorHex(obj.optString("color", "633FA8"), 0xFF633FA8);
        String url = obj.optString("url", HerBrand.CHANNEL_URL);
        out.add(new Badge(peer, preset, title, titleRu, about, aboutRu, color, url));
    }

    public static List<Badge> all() {
        ensureSynced();
        return allList;
    }

    public static List<Badge> forPeer(long peerId) {
        if (peerId == 0L) return Collections.emptyList();
        ensureSynced();
        List<Badge> list = byPeer.get(peerId);
        return list != null ? list : Collections.emptyList();
    }

    public static Badge primary(long peerId) {
        List<Badge> list = forPeer(peerId);
        return list.isEmpty() ? null : list.get(0);
    }

    public static boolean has(long peerId) {
        return primary(peerId) != null;
    }

    public static int badgeWidth(Paint paint, long peerId) {
        return has(peerId) ? AndroidUtilities.dp(20) : 0;
    }

    public static CharSequence withBadge(Context context, CharSequence name, long peerId) {
        Badge badge = primary(peerId);
        if (badge == null || TextUtils.isEmpty(name)) {
            return name;
        }
        Drawable d = createDrawable(badge, AndroidUtilities.dp(17));
        d.setBounds(0, 0, AndroidUtilities.dp(17), AndroidUtilities.dp(17));
        SpannableStringBuilder sb = new SpannableStringBuilder(name);
        sb.append("  ");
        int pos = sb.length() - 1;
        sb.setSpan(new ImageSpan(d, ImageSpan.ALIGN_CENTER), pos, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static Drawable createDrawable(Badge badge, int sizePx) {
        int bg = badge.color;
        int fg = HerDesign.palette().dark && isLightColor(bg) ? 0xFF1B142C : Color.WHITE;
        HerDesign.ScallopCrestDrawable d = new HerDesign.ScallopCrestDrawable(bg, fg, badge.glyphType());
        d.setSizePx(sizePx);
        return d;
    }

    public static void showBadgeSheet(Context context, Badge badge) {
        if (context == null || badge == null) return;
        try {
            HerDesign.Palette pal = HerDesign.palette();
            Dialog dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setBackground(HerDesign.squircle(pal.surface, 26));
            card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(18));

            HerDesign.EmblemView emblem = new HerDesign.EmblemView(context, badge.color, Color.WHITE, badge.glyphType());
            card.addView(emblem, LayoutHelper.createLinear(62, 62, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));
            emblem.spin(360f);

            TextView title = new TextView(context);
            title.setText(badge.displayTitle());
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
            title.setTypeface(AndroidUtilities.bold());
            title.setGravity(Gravity.CENTER);
            card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            TextView about = new TextView(context);
            about.setText(badge.displayAbout());
            about.setTextColor(pal.inkMuted);
            about.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            about.setGravity(Gravity.CENTER);
            card.addView(about, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

            if (!TextUtils.isEmpty(badge.url)) {
                TextView btn = new TextView(context);
                btn.setText(HerBrand.CHANNEL_HANDLE);
                btn.setTextColor(pal.onAccent);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                btn.setTypeface(AndroidUtilities.bold());
                btn.setGravity(Gravity.CENTER);
                btn.setBackground(HerDesign.pill(pal.accent));
                btn.setOnClickListener(v -> {
                    dialog.dismiss();
                    Browser.openUrl(context, badge.url);
                });
                card.addView(btn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44));
            }
            dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(300), ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    private static int parseColorHex(String hex, int fallback) {
        try {
            String s = hex.trim().replace("#", "");
            if (s.length() == 6) s = "FF" + s;
            return (int) Long.parseLong(s, 16);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean isLightColor(int c) {
        double lum = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255.0;
        return lum > 0.65;
    }

    private static long parseLongSafe(String s, long fallback) {
        try {
            return Long.parseLong(s.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean isRu() {
        try {
            String lang = LocaleController.getInstance().getCurrentLocale().getLanguage();
            return "ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static String readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) >= 0) {
            bos.write(buf, 0, n);
        }
        return bos.toString("UTF-8");
    }
}
