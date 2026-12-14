/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.Components.LayoutHelper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Firebase RTDB Cloud Badges v3 engine with ECDSA P-256 voucher verification,
 * redeemable complex codes/links with bounded N activations, channel/group normalization,
 * and 28 Material You 3 Duotone vector badges.
 */
public final class HerCloudBadges {

    // Public ECDSA P-256 verification key ONLY (private key & admin secret never ship in APK or repo)
    private static final String PUBLIC_KEY_B64 =
            "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEaH+bvvZG5ZcFi9twXHrj548VdiSc4qtBXHKKXN54kz3UIymFUkGgPbClP+L9lAj/IBJhA4b7s/ONdeAiT8g4nQ==";

    private static final int MAX_INLINE_BADGES = 3;
    private static final long SYNC_INTERVAL_MS = 3 * 60 * 1000L;
    private static final String CACHE_FILE = "hergram_cloud_badges_v3.json";

    public static final class PresetInfo {
        public final String id;
        public final int glyph;
        public final int crestShape;
        public final int color1;
        public final int color2;
        public final String titleEn;
        public final String titleRu;
        public final String aboutEn;
        public final String aboutRu;

        PresetInfo(String id, int glyph, int crestShape, int color1, int color2,
                   String titleEn, String titleRu, String aboutEn, String aboutRu) {
            this.id = id;
            this.glyph = glyph;
            this.crestShape = crestShape;
            this.color1 = color1;
            this.color2 = color2;
            this.titleEn = titleEn;
            this.titleRu = titleRu;
            this.aboutEn = aboutEn;
            this.aboutRu = aboutRu;
        }
    }

    public static final Map<String, PresetInfo> CATALOG;
    public static final List<PresetInfo> CATALOG_LIST;

    static {
        LinkedHashMap<String, PresetInfo> m = new LinkedHashMap<>();
        addPreset(m, "dev", HerDesign.GLYPH_DEV, HerDesign.CREST_SCALLOP, 0xFF633FA8, 0xFFA67DFF,
                "HerGram Developer", "Разработчик HerGram",
                "Created & maintains HerGram.", "Создатель и разработчик HerGram.");
        addPreset(m, "creator", HerDesign.GLYPH_CROWN, HerDesign.CREST_SHIELD, 0xFFF59E0B, 0xFF9333EA,
                "Project Founder", "Основатель @HerDlz",
                "Founder of HerGram & @HerDlz10.", "Основатель экосистемы HerMax / HerGram.");
        addPreset(m, "supporter", HerDesign.GLYPH_HEART, HerDesign.CREST_SCALLOP, 0xFFEC4899, 0xFF8B5CF6,
                "Supporter", "Саппортер HerGram",
                "Supported HerGram development with a donation.", "Поддержал развитие HerGram донатом.");
        addPreset(m, "patron", HerDesign.GLYPH_DIAMOND, HerDesign.CREST_DIAMOND, 0xFFF59E0B, 0xFFDB2777,
                "Patron", "Меценат проекта",
                "Generous patron helping HerGram grow.", "Крупный спонсор развития HerGram.");
        addPreset(m, "donor_cat", HerDesign.GLYPH_KITTY_HEART, HerDesign.CREST_SCALLOP, 0xFFF472B6, 0xFF9333EA,
                "Donor Kitty", "Донат-Котик",
                "Special cat lover & project supporter.", "Особый котик-покровитель проекта.");
        addPreset(m, "verified", HerDesign.GLYPH_VERIFIED, HerDesign.CREST_SCALLOP, 0xFF7B52CC, 0xFFA98BFF,
                "Verified", "Подтверждённый",
                "Verified HerGram profile or community.", "Подтверждённый профиль или канал.");
        addPreset(m, "official", HerDesign.GLYPH_SHIELD_CHECK, HerDesign.CREST_SHIELD, 0xFF5E4AE3, 0xFF9A7DFF,
                "Official Community", "Официальный чат / канал",
                "Official partner community verified by @HerDlz.", "Официальное сообщество, проверенное @HerDlz.");
        addPreset(m, "partner", HerDesign.GLYPH_INFINITY, HerDesign.CREST_HEX, 0xFF6366F1, 0xFFEC4899,
                "Partner", "Партнёр HerGram",
                "Official project partner.", "Официальный партнёр проекта.");
        addPreset(m, "friend", HerDesign.GLYPH_CROWN, HerDesign.CREST_SCALLOP, 0xFFC084FC, 0xFF818CF8,
                "HerGram Friend", "Друг @HerDlz",
                "Close friend of the developer.", "Близкий друг разработчика.");
        addPreset(m, "vip", HerDesign.GLYPH_DIAMOND, HerDesign.CREST_HEX, 0xFF0EA5E9, 0xFF8B5CF6,
                "VIP Status", "VIP статус",
                "Exclusive VIP member of HerGram.", "Эксклюзивный VIP-участник HerGram.");
        addPreset(m, "mod", HerDesign.GLYPH_SHIELD, HerDesign.CREST_SHIELD, 0xFF3B82F6, 0xFF6366F1,
                "Moderator", "Модератор",
                "Trusted community moderator.", "Модератор сообщества @HerDlz10.");
        addPreset(m, "og", HerDesign.GLYPH_FLAG, HerDesign.CREST_SHIELD, 0xFF10B981, 0xFF6366F1,
                "OG Pioneer", "Первопроходец (OG)",
                "Joined HerGram from the very beginning.", "С HerGram с самых первых версий.");
        addPreset(m, "beta", HerDesign.GLYPH_FLASK, HerDesign.CREST_HEX, 0xFF14B8A6, 0xFF6366F1,
                "Beta Tester", "Бета-тестер",
                "Helps test new HerGram builds & report bugs.", "Помогает тестировать новые сборки HerGram.");
        addPreset(m, "star", HerDesign.GLYPH_STAR, HerDesign.CREST_SCALLOP, 0xFF8E6FE6, 0xFFC4B5FD,
                "Supporter Star", "Участник @HerDlz10",
                "Active community member of @HerDlz10.", "Активный участник канала @HerDlz10.");
        addPreset(m, "kitty", HerDesign.GLYPH_KITTY, HerDesign.CREST_SCALLOP, 0xFF9E7BFF, 0xFFF472B6,
                "HerMax Kitty", "Котик HerMax",
                "Guardian of HerMax mascots.", "Хранитель талисманов HerMax.");
        addPreset(m, "paw", HerDesign.GLYPH_PAW, HerDesign.CREST_SCALLOP, 0xFFF472B6, 0xFFA855F7,
                "Soft Paws", "Лапка HerMax",
                "Purr-approved profile.", "Профиль с кошачьим одобрением.");
        addPreset(m, "music", HerDesign.GLYPH_MUSIC, HerDesign.CREST_SCALLOP, 0xFF5C3D99, 0xFF8B5CF6,
                "Music Lover", "Меломан",
                "Lives by playlists and tracks.", "Делится музыкой в HerGram.");
        addPreset(m, "headphones", HerDesign.GLYPH_HEADPHONES, HerDesign.CREST_HEX, 0xFF6D28D9, 0xFFEC4899,
                "DJ / Vibe", "Диджей / Вайб",
                "Curates tracks & mood.", "Создаёт музыкальный вайб.");
        addPreset(m, "flame", HerDesign.GLYPH_FLAME, HerDesign.CREST_SCALLOP, 0xFFF97316, 0xFFEF4444,
                "Streak Legend", "Легенда серий",
                "Long mutual streak holder.", "Обладатель длинной серии огоньков.");
        addPreset(m, "lightning", HerDesign.GLYPH_BOLT, HerDesign.CREST_DIAMOND, 0xFFFBBF24, 0xFF8B5CF6,
                "Turbo Lightning", "Молния",
                "Fastest responder in chat.", "Молниеносный участник чатов.");
        addPreset(m, "ghost", HerDesign.GLYPH_GHOST, HerDesign.CREST_SCALLOP, 0xFF64748B, 0xFF8E6FE6,
                "Stealth Ghost", "Призрак",
                "Master of privacy and stealth.", "Мастер приватности и антиудаления.");
        addPreset(m, "moon", HerDesign.GLYPH_MOON, HerDesign.CREST_SCALLOP, 0xFF312E81, 0xFF7C3AED,
                "Night Owl", "Ночной кодер",
                "Active when the city sleeps.", "Онлайн глубокой ночью.");
        addPreset(m, "coffee", HerDesign.GLYPH_COFFEE, HerDesign.CREST_SCALLOP, 0xFFB45309, 0xFF7C3AED,
                "Coffee Break", "Кофе-брейк",
                "Fueled by espresso and chats.", "Работает на кофеине и идеях.");
        addPreset(m, "sparkles", HerDesign.GLYPH_SPARKLES, HerDesign.CREST_SCALLOP, 0xFFA855F7, 0xFF38BDF8,
                "Stardust", "Звёздная пыль",
                "Bright aesthetic energy.", "Несёт эстетику и настроение.");
        addPreset(m, "rocket", HerDesign.GLYPH_ROCKET, HerDesign.CREST_HEX, 0xFFEF4444, 0xFF8B5CF6,
                "Launch Crew", "Ракета",
                "Early booster of new drops.", "Всегда на старте новых релизов.");
        addPreset(m, "bot", HerDesign.GLYPH_BOT, HerDesign.CREST_HEX, 0xFF0EA5E9, 0xFF633FA8,
                "Verified Bot", "Проверенный бот",
                "Helpful automation bot in HerGram.", "Проверенный бот сообщества.");
        addPreset(m, "channel", HerDesign.GLYPH_MEGAPHONE, HerDesign.CREST_SHIELD, 0xFF7C3AED, 0xFFF43F5E,
                "Featured Channel", "Топ-канал",
                "Featured channel in HerGram ecosystem.", "Рекомендованный канал HerGram.");
        addPreset(m, "h", HerDesign.GLYPH_H, HerDesign.CREST_SCALLOP, 0xFF633FA8, 0xFF8E6FE6,
                "HerGram Badge", "Значок HerGram",
                "Issued by @HerDlz.", "Выдан разработчиком @HerDlz.");

        CATALOG = Collections.unmodifiableMap(m);
        CATALOG_LIST = Collections.unmodifiableList(new ArrayList<>(m.values()));
    }

    private static void addPreset(Map<String, PresetInfo> m, String id, int glyph, int shape, int c1, int c2,
                                  String tEn, String tRu, String aEn, String aRu) {
        m.put(id, new PresetInfo(id, glyph, shape, c1, c2, tEn, tRu, aEn, aRu));
    }

    public static final class Badge {
        public final long peerId;
        public final String preset;
        public final String title;
        public final String titleRu;
        public final String about;
        public final String aboutRu;
        public final int color;
        public final int color2;
        public final int crestShape;
        public final String url;

        public Badge(long peerId, String preset, String title, String titleRu,
                     String about, String aboutRu, int color, int color2, int crestShape, String url) {
            this.peerId = peerId;
            this.preset = preset != null ? preset.toLowerCase(Locale.ROOT) : "h";
            this.title = title;
            this.titleRu = titleRu;
            this.about = about;
            this.aboutRu = aboutRu;
            this.color = color;
            this.color2 = color2;
            this.crestShape = crestShape;
            this.url = url;
        }

        public PresetInfo spec() {
            PresetInfo p = CATALOG.get(preset);
            return p != null ? p : CATALOG.get("h");
        }

        public String displayTitle() {
            if (isRu() && !TextUtils.isEmpty(titleRu)) return titleRu;
            if (!TextUtils.isEmpty(title)) return title;
            PresetInfo s = spec();
            return isRu() ? s.titleRu : s.titleEn;
        }

        public String displayAbout() {
            if (isRu() && !TextUtils.isEmpty(aboutRu)) return aboutRu;
            if (!TextUtils.isEmpty(about)) return about;
            PresetInfo s = spec();
            return isRu() ? s.aboutRu : s.aboutEn;
        }

        public int glyphType() {
            return spec().glyph;
        }
    }

    public static final class RedeemResult {
        public final boolean ok;
        public final String message;
        public final List<Badge> badges;

        RedeemResult(boolean ok, String message, List<Badge> badges) {
            this.ok = ok;
            this.message = message;
            this.badges = badges != null ? badges : Collections.emptyList();
        }
    }

    public interface RedeemCallback {
        void onResult(RedeemResult result);
    }

    /** Marker span so double calls to withBadge(...) never append duplicate icons. */
    private static final class BadgeMarkerSpan {
    }

    /** Renders 1..3 vector badges cleanly inside a single ImageSpan. */
    private static final class MultiBadgeDrawable extends Drawable {
        private final List<Drawable> items;
        private final int itemPx;
        private final int gapPx;

        MultiBadgeDrawable(List<Badge> badges, int itemPx, int gapPx) {
            this.itemPx = itemPx;
            this.gapPx = gapPx;
            int n = Math.min(badges.size(), MAX_INLINE_BADGES);
            this.items = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                this.items.add(createDrawable(badges.get(i), itemPx));
            }
        }

        @Override
        public int getIntrinsicWidth() {
            int n = items.size();
            return n == 0 ? 0 : n * itemPx + Math.max(0, n - 1) * gapPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return itemPx;
        }

        @Override
        protected void onBoundsChange(@NonNull Rect bounds) {
            super.onBoundsChange(bounds);
            int x = bounds.left;
            int y = bounds.top + Math.max(0, (bounds.height() - itemPx) / 2);
            for (Drawable d : items) {
                d.setBounds(x, y, x + itemPx, y + itemPx);
                x += itemPx + gapPx;
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (!items.isEmpty() && items.get(0).getBounds().isEmpty()) {
                onBoundsChange(new Rect(0, 0, getIntrinsicWidth(), getIntrinsicHeight()));
            }
            for (Drawable d : items) {
                d.draw(canvas);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            for (Drawable d : items) d.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter cf) {
            for (Drawable d : items) d.setColorFilter(cf);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static volatile Map<Long, List<Badge>> byPeer = Collections.emptyMap();
    private static volatile List<Badge> allList = Collections.emptyList();
    private static volatile long lastSyncAt;
    private static volatile boolean diskLoaded;
    private static final AtomicBoolean syncing = new AtomicBoolean(false);
    private static volatile PublicKey cachedPublicKey;

    private HerCloudBadges() {
    }

    /**
     * Converts Bot API / raw channel IDs (-1001234567890 -> -1234567890) cleanly to
     * Telegram Android dialogId format (>0 users/bots, <0 groups/supergroups/channels).
     */
    public static long normalizePeerId(long raw) {
        if (raw == 0L) return 0L;
        if (raw < -1_000_000_000_000L) {
            String s = String.valueOf(-raw);
            if (s.startsWith("100") && s.length() > 3) {
                try {
                    return -Long.parseLong(s.substring(3));
                } catch (Throwable ignored) {
                }
            }
        }
        return raw;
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
                HttpResult bRes = httpRequest(HerBrand.BADGES_ENDPOINT, "GET", null);
                HttpResult mRes = httpRequest(HerBrand.VMETA_ENDPOINT, "GET", null);
                HttpResult cRes = httpRequest(HerBrand.VCLAIMS_ENDPOINT, "GET", null);

                String badgesRaw = bRes.isOk() ? bRes.body : null;
                String vmetaRaw = mRes.isOk() ? mRes.body : null;
                String vclaimsRaw = cRes.isOk() ? cRes.body : null;

                if (badgesRaw == null || vmetaRaw == null) {
                    HttpResult proxyRes = httpRequest(HerBrand.PROXY_BADGES_ENDPOINT + "?action=bundle", "GET", null);
                    if (proxyRes.isOk() && !TextUtils.isEmpty(proxyRes.body)) {
                        JSONObject pObj = new JSONObject(proxyRes.body);
                        if (pObj.optBoolean("ok", false)) {
                            if (badgesRaw == null) badgesRaw = pObj.optString("badges_raw", "[]");
                            if (vmetaRaw == null) vmetaRaw = pObj.optString("vmeta_raw", "null");
                            if (vclaimsRaw == null) vclaimsRaw = pObj.optString("vclaims_raw", "null");
                        }
                    }
                }

                if (badgesRaw != null || vmetaRaw != null) {
                    JSONObject bundle = new JSONObject();
                    bundle.put("badges_raw", badgesRaw != null ? badgesRaw : "[]");
                    bundle.put("vmeta_raw", vmetaRaw != null ? vmetaRaw : "null");
                    bundle.put("vclaims_raw", vclaimsRaw != null ? vclaimsRaw : "null");
                    String serialized = bundle.toString();
                    parseAndApplyBundle(serialized, true);
                    lastSyncAt = System.currentTimeMillis();
                }
            } catch (Throwable ignored) {
            } finally {
                syncing.set(false);
                if (onUiDone != null) {
                    AndroidUtilities.runOnUIThread(onUiDone);
                }
                AndroidUtilities.runOnUIThread(() -> {
                    for (int a = 0; a < 4; a++) {
                        NotificationCenter.getInstance(a).postNotificationName(NotificationCenter.dialogsNeedReload);
                        NotificationCenter.getInstance(a).postNotificationName(
                                NotificationCenter.updateInterfaces,
                                MessagesController.UPDATE_MASK_NAME | MessagesController.UPDATE_MASK_CHAT_NAME
                        );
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
                    String raw = readAll(in);
                    if (raw.trim().startsWith("{") && raw.contains("\"badges_raw\"")) {
                        parseAndApplyBundle(raw, false);
                    } else {
                        JSONObject bundle = new JSONObject();
                        bundle.put("badges_raw", raw);
                        bundle.put("vmeta_raw", "null");
                        bundle.put("vclaims_raw", "null");
                        parseAndApplyBundle(bundle.toString(), false);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void parseAndApplyBundle(String bundleStr, boolean persist) {
        List<Badge> parsed = new ArrayList<>();
        try {
            JSONObject bundle = new JSONObject(bundleStr);
            String badgesRaw = bundle.optString("badges_raw", "[]").trim();
            String vmetaRaw = bundle.optString("vmeta_raw", "null").trim();
            String vclaimsRaw = bundle.optString("vclaims_raw", "null").trim();

            parseDirectBadges(parsed, badgesRaw);
            parseVoucherBadges(parsed, vmetaRaw, vclaimsRaw);
        } catch (Throwable ignored) {
            return;
        }

        Map<Long, List<Badge>> map = new HashMap<>();
        List<Badge> dedupAll = new ArrayList<>();
        Map<String, Boolean> seen = new HashMap<>();

        for (Badge b : parsed) {
            String key = b.peerId + ":" + b.preset;
            if (Boolean.TRUE.equals(seen.get(key))) continue;
            seen.put(key, Boolean.TRUE);
            dedupAll.add(b);

            List<Badge> list = map.get(b.peerId);
            if (list == null) {
                list = new ArrayList<>();
                map.put(b.peerId, list);
            }
            list.add(b);
        }
        allList = Collections.unmodifiableList(dedupAll);
        byPeer = Collections.unmodifiableMap(map);

        if (persist) {
            try {
                File f = new File(ApplicationLoader.applicationContext.getFilesDir(), CACHE_FILE);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(bundleStr.getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void parseDirectBadges(List<Badge> parsed, String raw) {
        try {
            if (TextUtils.isEmpty(raw) || "null".equalsIgnoreCase(raw)) return;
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
        } catch (Throwable ignored) {
        }
    }

    private static void parseVoucherBadges(List<Badge> parsed, String vmetaRaw, String vclaimsRaw) {
        try {
            if (TextUtils.isEmpty(vmetaRaw) || "null".equalsIgnoreCase(vmetaRaw)) return;
            if (TextUtils.isEmpty(vclaimsRaw) || "null".equalsIgnoreCase(vclaimsRaw)) return;
            JSONObject vmeta = new JSONObject(vmetaRaw);
            JSONObject vclaims = new JSONObject(vclaimsRaw);

            Iterator<String> cids = vmeta.keys();
            while (cids.hasNext()) {
                String cid = cids.next();
                JSONObject meta = vmeta.optJSONObject(cid);
                if (meta == null) continue;
                if (!verifyVoucherMeta(cid, meta)) continue;

                JSONObject cObj = vclaims.optJSONObject(cid);
                if (cObj == null) continue;
                Object slotsAny = cObj.opt("s");
                int maxUses = Math.max(1, meta.optInt("max", 1));

                String presetsCsv = meta.optString("presets", meta.optString("preset", "supporter"));
                String[] presetIds = presetsCsv.split("[,\\s]+");
                String title = meta.optString("title", "");
                String titleRu = meta.optString("title_ru", "");
                String about = meta.optString("about", "");
                String aboutRu = meta.optString("about_ru", "");
                String c1Hex = meta.optString("color", "");
                String c2Hex = meta.optString("color2", "");
                int shapeOverride = meta.optInt("shape", -1);
                String url = meta.optString("url", HerBrand.CHANNEL_URL);

                List<Long> peers = extractClaimedPeers(slotsAny, maxUses);
                for (long rawPeer : peers) {
                    long normPeer = normalizePeerId(rawPeer);
                    if (normPeer == 0L) continue;
                    for (String pid : presetIds) {
                        String cleanId = pid != null ? pid.trim().toLowerCase(Locale.ROOT) : "";
                        if (cleanId.isEmpty()) continue;
                        PresetInfo spec = CATALOG.get(cleanId);
                        if (spec == null) spec = CATALOG.get("h");
                        int c1 = !TextUtils.isEmpty(c1Hex) ? parseColorHex(c1Hex, spec.color1) : spec.color1;
                        int c2 = !TextUtils.isEmpty(c2Hex) ? parseColorHex(c2Hex, spec.color2) : spec.color2;
                        int shape = shapeOverride >= 0 ? shapeOverride : spec.crestShape;
                        parsed.add(new Badge(normPeer, cleanId, title, titleRu, about, aboutRu, c1, c2, shape, url));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<Long> extractClaimedPeers(Object slotsAny, int maxUses) {
        List<Long> out = new ArrayList<>();
        if (slotsAny instanceof JSONObject) {
            JSONObject sObj = (JSONObject) slotsAny;
            for (int i = 0; i < maxUses; i++) {
                JSONObject slotRec = sObj.optJSONObject(String.valueOf(i));
                if (slotRec != null) {
                    long p = slotRec.optLong("p", 0L);
                    if (p != 0L) out.add(p);
                }
            }
        } else if (slotsAny instanceof JSONArray) {
            JSONArray sArr = (JSONArray) slotsAny;
            for (int i = 0; i < Math.min(maxUses, sArr.length()); i++) {
                JSONObject slotRec = sArr.optJSONObject(i);
                if (slotRec != null) {
                    long p = slotRec.optLong("p", 0L);
                    if (p != 0L) out.add(p);
                }
            }
        }
        return out;
    }

    private static void addObjIfValid(List<Badge> out, JSONObject obj, long fallbackPeer) {
        if (obj == null) return;
        long peer = obj.has("peer") ? obj.optLong("peer", fallbackPeer) : fallbackPeer;
        peer = normalizePeerId(peer);
        if (peer == 0L) return;

        String preset = obj.optString("preset", "h").trim().toLowerCase(Locale.ROOT);
        PresetInfo spec = CATALOG.get(preset);
        if (spec == null) spec = CATALOG.get("h");

        String title = obj.optString("title", "");
        String titleRu = obj.optString("title_ru", "");
        String about = obj.optString("about", "");
        String aboutRu = obj.optString("about_ru", "");
        int color = obj.has("color") && !TextUtils.isEmpty(obj.optString("color", ""))
                ? parseColorHex(obj.optString("color"), spec.color1) : spec.color1;
        int color2 = obj.has("color2") && !TextUtils.isEmpty(obj.optString("color2", ""))
                ? parseColorHex(obj.optString("color2"), spec.color2) : spec.color2;
        int crestShape = obj.has("shape") ? obj.optInt("shape", spec.crestShape) : spec.crestShape;
        String url = obj.optString("url", HerBrand.CHANNEL_URL);
        out.add(new Badge(peer, preset, title, titleRu, about, aboutRu, color, color2, crestShape, url));
    }

    public static List<Badge> all() {
        ensureSynced();
        return allList;
    }

    public static List<Badge> forPeer(long peerId) {
        if (peerId == 0L) return Collections.emptyList();
        ensureSynced();
        long norm = normalizePeerId(peerId);
        List<Badge> list = byPeer.get(norm);
        return list != null ? list : Collections.emptyList();
    }

    public static List<Badge> forChat(long chatId) {
        if (chatId == 0L) return Collections.emptyList();
        return forPeer(chatId > 0L ? -chatId : normalizePeerId(chatId));
    }

    public static Badge primary(long peerId) {
        List<Badge> list = forPeer(peerId);
        return list.isEmpty() ? null : list.get(0);
    }

    public static boolean has(long peerId) {
        return primary(peerId) != null;
    }

    public static int badgeWidth(Paint paint, long peerId) {
        List<Badge> list = forPeer(peerId);
        if (list.isEmpty()) return 0;
        int count = Math.min(list.size(), MAX_INLINE_BADGES);
        return AndroidUtilities.dp(4) + count * AndroidUtilities.dp(17) + Math.max(0, count - 1) * AndroidUtilities.dp(2);
    }

    public static CharSequence withBadge(Context context, CharSequence name, long peerId) {
        if (TextUtils.isEmpty(name)) return name;
        if (name instanceof Spanned) {
            Spanned sp = (Spanned) name;
            BadgeMarkerSpan[] existing = sp.getSpans(0, sp.length(), BadgeMarkerSpan.class);
            if (existing != null && existing.length > 0) {
                return name;
            }
        }
        List<Badge> list = forPeer(peerId);
        if (list.isEmpty()) return name;

        MultiBadgeDrawable d = new MultiBadgeDrawable(list, AndroidUtilities.dp(17), AndroidUtilities.dp(2));
        d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());

        SpannableStringBuilder sb = new SpannableStringBuilder(name);
        sb.append("  ");
        int pos = sb.length() - 1;
        sb.setSpan(new ImageSpan(d, ImageSpan.ALIGN_CENTER), pos, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new BadgeMarkerSpan(), pos, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static CharSequence withChatBadge(Context context, CharSequence name, long chatId) {
        return withBadge(context, name, chatId > 0L ? -chatId : chatId);
    }

    public static Drawable createDrawable(Badge badge, int sizePx) {
        int bg1 = badge.color;
        int bg2 = badge.color2;
        int fg = HerDesign.palette().dark && isLightColor(bg1) ? 0xFF1B142C : Color.WHITE;
        HerDesign.ScallopCrestDrawable d = new HerDesign.ScallopCrestDrawable(bg1, bg2, fg, badge.glyphType(), badge.crestShape);
        d.setSizePx(sizePx);
        return d;
    }

    public static Drawable createPresetDrawable(PresetInfo spec, int sizePx) {
        int fg = HerDesign.palette().dark && isLightColor(spec.color1) ? 0xFF1B142C : Color.WHITE;
        HerDesign.ScallopCrestDrawable d = new HerDesign.ScallopCrestDrawable(spec.color1, spec.color2, fg, spec.glyph, spec.crestShape);
        d.setSizePx(sizePx);
        return d;
    }

    public static void showPeerBadgesIfAny(Context context, long peerId) {
        List<Badge> badges = forPeer(peerId);
        if (!badges.isEmpty()) {
            showBadgeSheet(context, badges.get(0));
        }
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

            int fg = pal.dark && isLightColor(badge.color) ? 0xFF1B142C : Color.WHITE;
            HerDesign.EmblemView emblem = new HerDesign.EmblemView(
                    context, badge.color, badge.color2, fg, badge.glyphType(), badge.crestShape);
            card.addView(emblem, LayoutHelper.createLinear(68, 68, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));
            emblem.spin(360f);

            TextView title = new TextView(context);
            title.setText(badge.displayTitle());
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
            title.setTypeface(AndroidUtilities.bold());
            title.setGravity(Gravity.CENTER);
            card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            TextView about = new TextView(context);
            about.setText(badge.displayAbout());
            about.setTextColor(pal.inkMuted);
            about.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            about.setGravity(Gravity.CENTER);
            card.addView(about, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

            List<Badge> allForPeer = forPeer(badge.peerId);
            if (allForPeer.size() > 1) {
                TextView more = new TextView(context);
                StringBuilder sb = new StringBuilder("Все значки владельца (" + allForPeer.size() + "): ");
                for (int i = 0; i < allForPeer.size(); i++) {
                    if (i > 0) sb.append(" · ");
                    sb.append(allForPeer.get(i).displayTitle());
                }
                more.setText(sb.toString());
                more.setTextColor(pal.textAccent);
                more.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                more.setGravity(Gravity.CENTER);
                more.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));
                more.setBackground(HerDesign.squircle(pal.surfaceAlt, 12));
                card.addView(more, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));
            }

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
            dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(306), ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    // --- Voucher Verification & Code / Link Redemption ---

    private static PublicKey getPublicKey() throws Exception {
        if (cachedPublicKey != null) return cachedPublicKey;
        byte[] raw = Base64.decode(PUBLIC_KEY_B64, Base64.DEFAULT);
        cachedPublicKey = KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(raw));
        return cachedPublicKey;
    }

    private static boolean verifyVoucherMeta(String cid, JSONObject obj) {
        try {
            String presets = obj.optString("presets", obj.optString("preset", ""));
            int max = obj.optInt("max", 1);
            long ts = obj.optLong("t", 0L);
            int allowChats = obj.optInt("allow_chats", 1);
            int shape = obj.optInt("shape", -1);
            String c1 = obj.optString("color", "");
            String c2 = obj.optString("color2", "");
            String tEn = obj.optString("title", "");
            String tRu = obj.optString("title_ru", "");
            String sigB64 = obj.optString("sig", "");
            if (TextUtils.isEmpty(cid) || TextUtils.isEmpty(presets) || TextUtils.isEmpty(sigB64) || max < 1 || max > 5000) {
                return false;
            }
            String canonical = "HGV1|" + cid + "|" + presets + "|" + max + "|" + ts + "|" + allowChats
                    + "|" + shape + "|" + sanitizeSigField(c1) + "|" + sanitizeSigField(c2)
                    + "|" + sanitizeSigField(tEn) + "|" + sanitizeSigField(tRu);
            byte[] sigBytes = Base64.decode(sigB64, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            Signature s = Signature.getInstance("SHA256withECDSA");
            s.initVerify(getPublicKey());
            s.update(canonical.getBytes(StandardCharsets.UTF_8));
            return s.verify(sigBytes);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String sanitizeSigField(String s) {
        return s == null ? "" : s.trim().replace("|", " ");
    }

    public static String normalizeCodeInput(String raw) {
        if (TextUtils.isEmpty(raw)) return "";
        String cleaned = raw.replaceAll("[\\s\\u200B-\\u200D\\uFEFF]+", "").trim();
        if (cleaned.contains("://") || cleaned.startsWith("tg:") || cleaned.contains("badge=") || cleaned.contains("hergram-code=")) {
            try {
                String extracted = extractBadgeCodeFromUri(Uri.parse(cleaned));
                if (!TextUtils.isEmpty(extracted)) {
                    return extracted;
                }
            } catch (Throwable ignored) {
            }
        }
        return cleaned.replaceAll("[\\u2010-\\u2015\\u2212]", "-").toUpperCase(Locale.ROOT);
    }

    public static String extractBadgeCodeFromUri(Uri uri) {
        if (uri == null) return null;
        try {
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "";
            if ("tg".equals(scheme) && uri.isOpaque() && uri.getSchemeSpecificPart() != null) {
                uri = Uri.parse("tg://" + uri.getSchemeSpecificPart());
            }
            String full = uri.toString();
            String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
            String path = uri.getPath() != null ? uri.getPath().toLowerCase(Locale.ROOT) : "";
            String frag = uri.getFragment() != null ? uri.getFragment() : "";

            String code = uri.getQueryParameter("badge");
            if (TextUtils.isEmpty(code)) code = uri.getQueryParameter("hergram_badge");
            if (TextUtils.isEmpty(code) && ("hergram".equals(host) || "hergram_badge".equals(host) || path.contains("hergram"))) {
                code = uri.getQueryParameter("code");
            }
            if (TextUtils.isEmpty(code) && !TextUtils.isEmpty(frag)) {
                for (String prefix : new String[]{"hergram-code=", "redeem="}) {
                    int idx = frag.indexOf(prefix);
                    if (idx >= 0) {
                        code = frag.substring(idx + prefix.length());
                        int amp = code.indexOf('&');
                        if (amp >= 0) code = code.substring(0, amp);
                        break;
                    }
                }
            }
            if (TextUtils.isEmpty(code) && "tg".equals(scheme) && full.contains("hergram")) {
                Uri normalized = Uri.parse(full.replaceFirst("(?i)^tg:(//)?", "https://tg/"));
                code = normalized.getQueryParameter("badge");
                if (TextUtils.isEmpty(code)) code = normalized.getQueryParameter("code");
            }
            if (code != null) {
                code = code.replaceAll("[\\s\\u200B-\\u200D\\uFEFF]+", "").toUpperCase(Locale.ROOT);
                if (code.matches("[A-Z0-9_-]{4,64}")) {
                    return code;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static void redeemCode(int account, String rawCode, long targetPeerId, RedeemCallback callback) {
        final String code = normalizeCodeInput(rawCode);
        if (!code.matches("[A-Z0-9_-]{4,64}")) {
            if (callback != null) AndroidUtilities.runOnUIThread(() ->
                    callback.onResult(new RedeemResult(false, "Неверный формат кода. Пример: ABCD_123FHG456", null)));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                long myUid = UserConfig.getInstance(account).getClientUserId();
                if (myUid <= 0) {
                    postRedeem(callback, false, "Сначала войдите в аккаунт Telegram.", null);
                    return;
                }
                long chosenPeer = normalizePeerId(targetPeerId != 0L ? targetPeerId : myUid);

                JSONObject codeDoc = null;
                Object existingSlotsFromProxy = null;
                boolean confirmedMissing = false;
                boolean useProxyFallback = false;

                HttpResult directRes = httpRequest(HerBrand.codeEndpoint(code), "GET", null);
                if (directRes.isOk()) {
                    String trimmed = directRes.body != null ? directRes.body.trim() : "";
                    if (TextUtils.isEmpty(trimmed) || "null".equalsIgnoreCase(trimmed)) {
                        confirmedMissing = true;
                    } else {
                        codeDoc = new JSONObject(trimmed);
                    }
                } else {
                    if (directRes.code == 404) {
                        confirmedMissing = true;
                    } else {
                        HttpResult proxyRes = httpRequest(
                                HerBrand.PROXY_BADGES_ENDPOINT + "?action=code&app=hergram&code=" + Uri.encode(code),
                                "GET", null);
                        if (proxyRes.isOk() && !TextUtils.isEmpty(proxyRes.body)) {
                            JSONObject wrap = new JSONObject(proxyRes.body);
                            if (wrap.optBoolean("ok", false)) {
                                useProxyFallback = true;
                                if (!wrap.optBoolean("found", false)) {
                                    confirmedMissing = true;
                                } else {
                                    codeDoc = wrap.optJSONObject("doc");
                                    existingSlotsFromProxy = wrap.opt("claims");
                                    if (existingSlotsFromProxy == JSONObject.NULL) {
                                        existingSlotsFromProxy = null;
                                    }
                                }
                            }
                        } else if (proxyRes.code == 404) {
                            confirmedMissing = true;
                        }
                    }
                }

                if (confirmedMissing) {
                    postRedeem(callback, false, "Код «" + code + "» не найден или был отозван.", null);
                    return;
                }
                if (codeDoc == null) {
                    postRedeem(callback, false, "Нет связи с сервером значков (проверьте интернет).", null);
                    return;
                }

                String cid = codeDoc.optString("cid", "");
                if (!verifyVoucherMeta(cid, codeDoc)) {
                    postRedeem(callback, false, "Подпись кода недействительна.", null);
                    return;
                }
                int allowChats = codeDoc.optInt("allow_chats", 1);
                if (chosenPeer < 0L && allowChats == 0) {
                    postRedeem(callback, false, "Этот код предназначен только для личного профиля (не для каналов/групп).", null);
                    return;
                }

                int maxUses = Math.max(1, codeDoc.optInt("max", 1));
                Object slotsAny = codeDoc.opt("s");
                if (!(slotsAny instanceof JSONObject) && !(slotsAny instanceof JSONArray)) {
                    postRedeem(callback, false, "В ваучере отсутствуют слоты активации.", null);
                    return;
                }

                // Check existing claims (reuse proxy claims if we already came through Cloudflare)
                Object existingSlots = existingSlotsFromProxy;
                if (!useProxyFallback) {
                    HttpResult claimsRes = httpRequest(HerBrand.FIREBASE_RTDB_BASE + "/vclaims/" + Uri.encode(cid) + "/s.json", "GET", null);
                    if (claimsRes.isOk()) {
                        String ct = claimsRes.body != null ? claimsRes.body.trim() : "";
                        if (!TextUtils.isEmpty(ct) && !"null".equalsIgnoreCase(ct)) {
                            existingSlots = ct.startsWith("[") ? new JSONArray(ct) : new JSONObject(ct);
                        }
                    }
                }

                List<Long> alreadyPeers = extractClaimedPeers(existingSlots, maxUses);
                if (alreadyPeers.contains(chosenPeer)) {
                    postRedeem(callback, false, "Этот значок уже активирован на выбранный профиль/канал.", null);
                    return;
                }

                // Find free slots and atomically try claiming (direct RTDB first, Cloudflare proxy fallback)
                boolean claimed = false;
                boolean hadNetFail = false;
                long nowSec = System.currentTimeMillis() / 1000L;
                for (int i = 0; i < maxUses; i++) {
                    if (isSlotTaken(existingSlots, i)) continue;
                    String token = extractSlotToken(slotsAny, i);
                    if (token.length() < 8) continue;

                    if (!useProxyFallback) {
                        HttpResult pRes = httpRequest(HerBrand.voucherProofSlotEndpoint(cid, i), "PUT", "\"" + token + "\"");
                        if (pRes.isOk()) {
                            JSONObject claimPayload = new JSONObject();
                            claimPayload.put("p", chosenPeer);
                            claimPayload.put("by", myUid);
                            claimPayload.put("t", nowSec);
                            HttpResult cRes = httpRequest(HerBrand.voucherClaimsSlotEndpoint(cid, i), "PUT", claimPayload.toString());
                            if (cRes.isOk()) {
                                claimed = true;
                                break;
                            }
                            if (cRes.code <= 0 || cRes.code >= 500) {
                                useProxyFallback = true;
                            } else {
                                continue;
                            }
                        } else if (pRes.code <= 0 || pRes.code >= 500) {
                            useProxyFallback = true;
                        } else {
                            continue;
                        }
                    }

                    if (useProxyFallback) {
                        JSONObject proxyBody = new JSONObject();
                        proxyBody.put("action", "claim_slot");
                        proxyBody.put("cid", cid);
                        proxyBody.put("slot", i);
                        proxyBody.put("token", token);
                        proxyBody.put("p", chosenPeer);
                        proxyBody.put("by", myUid);
                        proxyBody.put("t", nowSec);
                        HttpResult pxClaim = httpRequest(HerBrand.PROXY_BADGES_ENDPOINT, "POST", proxyBody.toString());
                        if (pxClaim.isOk()) {
                            claimed = true;
                            break;
                        } else if (pxClaim.code <= 0 || pxClaim.code >= 500) {
                            hadNetFail = true;
                        }
                    }
                }

                if (!claimed) {
                    postRedeem(callback, false,
                            hadNetFail
                                    ? "Не удалось завершить активацию (проблема с сетью). Попробуйте ещё раз."
                                    : "Все активации этого кода (" + maxUses + "/" + maxUses + ") уже разобраны!",
                            null);
                    return;
                }

                // Build preview badges immediately & trigger full background sync
                List<Badge> granted = new ArrayList<>();
                String presetsCsv = codeDoc.optString("presets", codeDoc.optString("preset", "supporter"));
                String[] ids = presetsCsv.split("[,\\s]+");
                String tEn = codeDoc.optString("title", "");
                String tRu = codeDoc.optString("title_ru", "");
                String aEn = codeDoc.optString("about", "");
                String aRu = codeDoc.optString("about_ru", "");
                String c1Hex = codeDoc.optString("color", "");
                String c2Hex = codeDoc.optString("color2", "");
                int shapeOverride = codeDoc.optInt("shape", -1);
                String url = codeDoc.optString("url", HerBrand.CHANNEL_URL);
                for (String id : ids) {
                    String cleanId = id != null ? id.trim().toLowerCase(Locale.ROOT) : "";
                    if (cleanId.isEmpty()) continue;
                    PresetInfo spec = CATALOG.get(cleanId);
                    if (spec == null) spec = CATALOG.get("h");
                    int c1 = !TextUtils.isEmpty(c1Hex) ? parseColorHex(c1Hex, spec.color1) : spec.color1;
                    int c2 = !TextUtils.isEmpty(c2Hex) ? parseColorHex(c2Hex, spec.color2) : spec.color2;
                    int shape = shapeOverride >= 0 ? shapeOverride : spec.crestShape;
                    granted.add(new Badge(chosenPeer, cleanId, tEn, tRu, aEn, aRu, c1, c2, shape, url));
                }

                syncNow(() -> postRedeem(callback, true, "Значок успешно активирован!", granted));
            } catch (Throwable e) {
                postRedeem(callback, false, "Ошибка сети при проверке кода: " + e.getMessage(), null);
            }
        });
    }

    private static boolean isSlotTaken(Object existingSlots, int idx) {
        if (existingSlots instanceof JSONObject) {
            return ((JSONObject) existingSlots).has(String.valueOf(idx));
        }
        if (existingSlots instanceof JSONArray) {
            JSONArray arr = (JSONArray) existingSlots;
            return idx < arr.length() && !arr.isNull(idx);
        }
        return false;
    }

    private static String extractSlotToken(Object slotsAny, int idx) {
        if (slotsAny instanceof JSONObject) {
            return ((JSONObject) slotsAny).optString(String.valueOf(idx), "");
        }
        if (slotsAny instanceof JSONArray) {
            JSONArray arr = (JSONArray) slotsAny;
            return idx >= 0 && idx < arr.length() && !arr.isNull(idx) ? arr.optString(idx, "") : "";
        }
        return "";
    }

    private static void postRedeem(RedeemCallback cb, boolean ok, String msg, List<Badge> badges) {
        if (cb != null) {
            AndroidUtilities.runOnUIThread(() -> cb.onResult(new RedeemResult(ok, msg, badges)));
        }
    }

    /**
     * Opens styled HerGram Code Redemption dialog (optionally pre-filled from deep link)
     * with ability to pick personal profile OR user's own admin channel/group.
     */
    public static void openRedeemDialog(Context context, int account, @Nullable String prefillCode, @Nullable Runnable onClaimed) {
        if (context == null) return;
        HerDesign.Palette pal = HerDesign.palette();

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 26));
        card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        HerDesign.EmblemView emblem = new HerDesign.EmblemView(context, 0xFFEC4899, 0xFF8B5CF6, Color.WHITE, HerDesign.GLYPH_HEART, HerDesign.CREST_SCALLOP);
        header.addView(emblem, LayoutHelper.createLinear(44, 44, 0, 0, 12, 0));
        emblem.spin(360f);

        LinearLayout hCol = new LinearLayout(context);
        hCol.setOrientation(LinearLayout.VERTICAL);
        TextView hTitle = new TextView(context);
        hTitle.setText("Активация кода значка");
        hTitle.setTextColor(pal.ink);
        hTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        hTitle.setTypeface(AndroidUtilities.bold());
        hCol.addView(hTitle);

        TextView hSub = new TextView(context);
        hSub.setText("Код от @HerDlz · профиль, группа или канал");
        hSub.setTextColor(pal.inkMuted);
        hSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        hCol.addView(hSub);
        header.addView(hCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        card.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        EditText input = new EditText(context);
        input.setHint("Например: ABCD_123FHG456");
        input.setHintTextColor(pal.inkMuted);
        input.setTextColor(pal.ink);
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        input.setTypeface(AndroidUtilities.bold());
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setBackground(HerDesign.outlineSquircle(pal.surfaceAlt, pal.accentDim, 1.2f, 14));
        input.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(11), AndroidUtilities.dp(14), AndroidUtilities.dp(11));
        if (!TextUtils.isEmpty(prefillCode)) {
            input.setText(prefillCode.trim().toUpperCase(Locale.ROOT));
            input.setSelection(input.getText().length());
        }
        card.addView(input, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        // Target selector (Self OR user's channels/groups)
        final long myUid = UserConfig.getInstance(account).getClientUserId();
        final List<Long> targetIds = new ArrayList<>();
        final List<String> targetLabels = new ArrayList<>();
        targetIds.add(myUid);
        targetLabels.add("Мой профиль (" + myUid + ")");

        try {
            ArrayList<TLRPC.Dialog> dialogs = MessagesController.getInstance(account).getAllDialogs();
            for (int i = 0; i < dialogs.size(); i++) {
                TLRPC.Dialog dlg = dialogs.get(i);
                if (dlg.id < 0) {
                    TLRPC.Chat ch = MessagesController.getInstance(account).getChat(-dlg.id);
                    if (ch != null && (ch.creator || ChatObject.hasAdminRights(ch))) {
                        String kind = ChatObject.isChannelAndNotMegaGroup(ch) ? "Канал: " : "Группа: ";
                        targetIds.add(dlg.id);
                        targetLabels.add(kind + ch.title);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        final int[] selectedIdx = {0};
        TextView targetBtn = new TextView(context);
        targetBtn.setText("Куда: " + targetLabels.get(0) + (targetIds.size() > 1 ? "  ▾" : ""));
        targetBtn.setTextColor(pal.ink);
        targetBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        targetBtn.setBackground(HerDesign.squircle(pal.surfaceAlt, 12));
        targetBtn.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(9), AndroidUtilities.dp(12), AndroidUtilities.dp(9));
        if (targetIds.size() > 1) {
            targetBtn.setOnClickListener(v -> {
                AlertDialog.Builder b = new AlertDialog.Builder(context);
                b.setTitle("Выберите профиль, канал или группу");
                b.setItems(targetLabels.toArray(new String[0]), (d, w) -> {
                    selectedIdx[0] = w;
                    targetBtn.setText("Куда: " + targetLabels.get(w) + "  ▾");
                });
                b.show();
            });
        }
        card.addView(targetBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        TextView statusTxt = new TextView(context);
        statusTxt.setTextColor(pal.inkMuted);
        statusTxt.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        statusTxt.setVisibility(View.GONE);
        card.addView(statusTxt, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout btnRow = new LinearLayout(context);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView pasteBtn = new TextView(context);
        pasteBtn.setText("Вставить");
        pasteBtn.setTextColor(pal.ink);
        pasteBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        pasteBtn.setTypeface(AndroidUtilities.bold());
        pasteBtn.setGravity(Gravity.CENTER);
        pasteBtn.setBackground(HerDesign.pill(pal.surfaceAlt));
        pasteBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(context);
                    if (clip != null) {
                        String norm = normalizeCodeInput(clip.toString());
                        input.setText(norm);
                        input.setSelection(input.getText().length());
                    }
                }
            } catch (Throwable ignored) {
            }
        });
        btnRow.addView(pasteBtn, LayoutHelper.createLinear(0, 42, 0.9f, 0, 0, 8, 0));

        TextView activateBtn = new TextView(context);
        activateBtn.setText("Активировать");
        activateBtn.setTextColor(pal.onAccent);
        activateBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        activateBtn.setTypeface(AndroidUtilities.bold());
        activateBtn.setGravity(Gravity.CENTER);
        activateBtn.setBackground(HerDesign.pill(pal.accent));
        activateBtn.setOnClickListener(v -> {
            String raw = input.getText().toString().trim();
            if (raw.isEmpty()) {
                statusTxt.setText("Введите код вида ABCD_123FHG456");
                statusTxt.setVisibility(View.VISIBLE);
                return;
            }
            activateBtn.setEnabled(false);
            activateBtn.setText("Проверка...");
            statusTxt.setVisibility(View.GONE);
            redeemCode(account, raw, targetIds.get(selectedIdx[0]), res -> {
                activateBtn.setEnabled(true);
                activateBtn.setText("Активировать");
                if (res.ok) {
                    dialog.dismiss();
                    if (!res.badges.isEmpty()) {
                        showBadgeSheet(context, res.badges.get(0));
                    }
                    if (onClaimed != null) onClaimed.run();
                } else {
                    statusTxt.setText(res.message);
                    statusTxt.setTextColor(0xFFFF7A90);
                    statusTxt.setVisibility(View.VISIBLE);
                }
            });
        });
        btnRow.addView(activateBtn, LayoutHelper.createLinear(0, 42, 1.3f));

        card.addView(btnRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(320), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    public static void showSupporterDialog(Context context, int account, @Nullable Runnable onClaimed) {
        if (context == null) return;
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

        HerDesign.EmblemView emblem = new HerDesign.EmblemView(
                context, 0xFFEC4899, 0xFF8B5CF6, Color.WHITE, HerDesign.GLYPH_HEART, HerDesign.CREST_SCALLOP);
        card.addView(emblem, LayoutHelper.createLinear(70, 70, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));
        emblem.spin(360f);

        TextView title = new TextView(context);
        title.setText("Значок Саппортера HerGram");
        title.setTextColor(pal.ink);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        title.setTypeface(AndroidUtilities.bold());
        title.setGravity(Gravity.CENTER);
        card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        TextView desc = new TextView(context);
        desc.setText("Выдаётся тем, кто поддержал разработку HerGram донатом. "
                + "Напишите " + HerBrand.AUTHOR_HANDLE + " или загляните в " + HerBrand.CHANNEL_HANDLE
                + " — вы получите персональный код активации или прямую ссылку.");
        desc.setTextColor(pal.inkMuted);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        desc.setGravity(Gravity.CENTER);
        card.addView(desc, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        TextView btnCode = new TextView(context);
        btnCode.setText("У меня уже есть код");
        btnCode.setTextColor(pal.onAccent);
        btnCode.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        btnCode.setTypeface(AndroidUtilities.bold());
        btnCode.setGravity(Gravity.CENTER);
        btnCode.setBackground(HerDesign.pill(pal.accent));
        btnCode.setOnClickListener(v -> {
            dialog.dismiss();
            openRedeemDialog(context, account, null, onClaimed);
        });
        card.addView(btnCode, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44, 0, 0, 0, 8));

        TextView btnDev = new TextView(context);
        btnDev.setText("Написать " + HerBrand.AUTHOR_HANDLE + " (поддержать)");
        btnDev.setTextColor(pal.ink);
        btnDev.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        btnDev.setTypeface(AndroidUtilities.bold());
        btnDev.setGravity(Gravity.CENTER);
        btnDev.setBackground(HerDesign.pill(pal.surfaceAlt));
        btnDev.setOnClickListener(v -> {
            dialog.dismiss();
            Browser.openUrl(context, HerBrand.AUTHOR_URL);
        });
        card.addView(btnDev, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 40));

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(312), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    public static void showAllCatalogDialog(Context context) {
        if (context == null) return;
        HerDesign.Palette pal = HerDesign.palette();
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 26));
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(16));

        TextView head = new TextView(context);
        head.setText("Каталог значков (" + CATALOG_LIST.size() + ")");
        head.setTextColor(pal.ink);
        head.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        head.setTypeface(AndroidUtilities.bold());
        card.addView(head, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        ScrollView scroll = new ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);

        for (PresetInfo p : CATALOG_LIST) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(HerDesign.squircle(pal.surfaceAlt, 14));
            row.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));

            int fg = pal.dark && isLightColor(p.color1) ? 0xFF1B142C : Color.WHITE;
            HerDesign.EmblemView emb = new HerDesign.EmblemView(context, p.color1, p.color2, fg, p.glyph, p.crestShape);
            row.addView(emb, LayoutHelper.createLinear(34, 34, 0, 0, 10, 0));

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(context);
            t.setText((isRu() ? p.titleRu : p.titleEn) + "  [" + p.id + "]");
            t.setTextColor(pal.ink);
            t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            t.setTypeface(AndroidUtilities.bold());
            col.addView(t);

            TextView d = new TextView(context);
            d.setText(isRu() ? p.aboutRu : p.aboutEn);
            d.setTextColor(pal.inkMuted);
            d.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            col.addView(d);

            row.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
            row.setOnClickListener(v -> emb.spin(360f));
            list.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));
        }

        scroll.addView(list);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(360), 0, 0, 0, 10));

        TextView close = new TextView(context);
        close.setText("Закрыть");
        close.setTextColor(pal.onAccent);
        close.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        close.setTypeface(AndroidUtilities.bold());
        close.setGravity(Gravity.CENTER);
        close.setBackground(HerDesign.pill(pal.accent));
        close.setOnClickListener(v -> dialog.dismiss());
        card.addView(close, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 40));

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(322), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    // --- Helpers ---

    private static final class HttpResult {
        final int code;
        final String body;
        final String error;

        HttpResult(int code, String body, String error) {
            this.code = code;
            this.body = body;
            this.error = error;
        }

        boolean isOk() {
            return code >= 200 && code < 300;
        }
    }

    private static HttpResult httpRequest(String urlStr, String method, @Nullable String jsonBody) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(9000);
            conn.setReadTimeout(12_000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "HerGram/" + HerBrand.APP_VERSION);
            if (jsonBody != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = conn.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            String res = stream != null ? readAll(stream) : "";
            return new HttpResult(code, res, null);
        } catch (Throwable e) {
            return new HttpResult(-1, null, e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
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
