/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.graphics.Color;
import android.os.Build;
import android.text.TextUtils;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/**
 * Real Material You 3 Expressive Tonal Palette Engine supporting White/Light, Tonal Dark,
 * AMOLED Pure Black, 14 curated palettes, full 360-degree custom HSV/HEX seeds,
 * Android 12+ Wallpaper Monet, live Telegram refresh, and preset export/import.
 */
public final class HerTheme {

    public static final int[] SEEDS = {
            0xFF6750A4, // Material Violet
            0xFF8E6FE6, // Soft Lavender
            0xFF5D8A2F, // Pixel Lime
            0xFF1B6CA8, // Ocean Blue
            0xFF2F55D4, // Royal Cobalt
            0xFF0E8A9C, // Cyber Cyan
            0xFF2D7A5E, // Emerald Sage
            0xFF0F8B78, // Mint Teal
            0xFFC94A8C, // Sakura Blossom
            0xFFC43B5A, // Crimson Rose
            0xFFD95B38, // Coral Flame
            0xFFD08322, // Solar Amber
            0xFFB8962E, // Warm Gold
            0xFF5A5D6A  // Graphite Mono
    };

    public static final String[] SEED_NAMES = {
            "Фиалка M3",
            "Лаванда",
            "Pixel Лайм",
            "Океан",
            "Кобальт",
            "Циан",
            "Шалфей",
            "Мята",
            "Сакура",
            "Рубин",
            "Коралл",
            "Янтарь",
            "Золото",
            "Стекло-серый"
    };

    public static final class TonalScheme {
        public final boolean dark;
        public final boolean amoled;
        public final boolean mono;
        public final int seed;
        public final int bg;
        public final int surface;
        public final int surfaceLow;
        public final int surfaceHigh;
        public final int primary;
        public final int textAccent;
        public final int onPrimary;
        public final int primaryContainer;
        public final int onPrimaryContainer;
        public final int secondaryContainer;
        public final int onSecondaryContainer;
        public final int ink;
        public final int inkMuted;
        public final int outline;
        public final int outBubble;
        public final int outBubbleSelected;
        public final int inBubble;

        TonalScheme(boolean dark, boolean amoled, boolean mono, int seed, int bg, int surface, int surfaceLow, int surfaceHigh,
                    int primary, int textAccent, int onPrimary, int primaryContainer, int onPrimaryContainer,
                    int secondaryContainer, int onSecondaryContainer,
                    int ink, int inkMuted, int outline,
                    int outBubble, int outBubbleSelected, int inBubble) {
            this.dark = dark;
            this.amoled = amoled;
            this.mono = mono;
            this.seed = seed;
            this.bg = bg;
            this.surface = surface;
            this.surfaceLow = surfaceLow;
            this.surfaceHigh = surfaceHigh;
            this.primary = primary;
            this.textAccent = textAccent;
            this.onPrimary = onPrimary;
            this.primaryContainer = primaryContainer;
            this.onPrimaryContainer = onPrimaryContainer;
            this.secondaryContainer = secondaryContainer;
            this.onSecondaryContainer = onSecondaryContainer;
            this.ink = ink;
            this.inkMuted = inkMuted;
            this.outline = outline;
            this.outBubble = outBubble;
            this.outBubbleSelected = outBubbleSelected;
            this.inBubble = inBubble;
        }
    }

    private static volatile int cachedWallpaperSeed;
    private static volatile long lastWallpaperReadMs;

    private static volatile TonalScheme cachedScheme;
    private static volatile int cachedSchemeKey = Integer.MIN_VALUE;

    private HerTheme() {
    }

    public static boolean isEnabled() {
        return HerPrefs.violetTheme();
    }

    public static boolean isEffectiveDark() {
        int mode = HerPrefs.themeSurfaceMode();
        if (mode == HerPrefs.SURFACE_LIGHT) return false;
        if (mode == HerPrefs.SURFACE_DARK || mode == HerPrefs.SURFACE_AMOLED) return true;
        return Theme.isCurrentThemeDark();
    }

    public static boolean isAmoled() {
        return HerPrefs.themeSurfaceMode() == HerPrefs.SURFACE_AMOLED;
    }

    public static int activeSeed() {
        if (HerPrefs.useWallpaperMonet() && Build.VERSION.SDK_INT >= 31) {
            long now = System.currentTimeMillis();
            if (cachedWallpaperSeed == 0 || now - lastWallpaperReadMs > 60_000L) {
                cachedWallpaperSeed = readWallpaperSeed(HerPrefs.themeSeed());
                lastWallpaperReadMs = now;
            }
            return cachedWallpaperSeed;
        }
        return HerPrefs.themeSeed();
    }

    private static int readWallpaperSeed(int fallback) {
        if (Build.VERSION.SDK_INT < 27) {
            return fallback;
        }
        try {
            WallpaperManager wm = WallpaperManager.getInstance(ApplicationLoader.applicationContext);
            WallpaperColors colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
            if (colors != null) {
                return colors.getPrimaryColor().toArgb();
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    public static void invalidateCache() {
        cachedScheme = null;
        cachedSchemeKey = Integer.MIN_VALUE;
    }

    public static TonalScheme scheme() {
        final boolean dark = isEffectiveDark();
        final boolean amoled = isAmoled();
        final int seed = activeSeed();
        final int contrast = HerPrefs.themeContrast();
        final int tint = HerPrefs.bubbleTintStrength();
        final int key = (seed * 31) ^ (dark ? 1 : 0) ^ (amoled ? 2 : 0) ^ (contrast << 4) ^ (tint << 7);
        TonalScheme cur = cachedScheme;
        if (cur != null && cachedSchemeKey == key) {
            return cur;
        }
        cur = buildScheme(seed, dark, amoled, contrast, tint);
        cachedScheme = cur;
        cachedSchemeKey = key;
        return cur;
    }

    public static TonalScheme buildScheme(int seed, boolean dark, boolean amoled, int contrast) {
        return buildScheme(seed, dark, amoled, contrast, HerPrefs.bubbleTintStrength());
    }

    public static TonalScheme buildScheme(int seed, boolean dark, boolean amoled, int contrast, int bubbleTint) {
        float[] hsl = new float[3];
        ColorUtils.colorToHSL(seed, hsl);
        boolean isMono = hsl[1] < 0.14f || hsl[2] > 0.88f || hsl[2] < 0.08f;
        float h = isMono ? 222f : hsl[0];
        float satBoost = contrast == 0 ? 0.72f : (contrast == 2 ? 1.25f : 1.0f);
        float baseSat = isMono ? 0.08f : clamp(hsl[1] * satBoost, 0.28f, 0.88f);
        float neutralSat = isMono ? 0.05f : clamp(baseSat * 0.22f, 0.06f, 0.20f);

        float bubbleRatioDark = bubbleTint == 0 ? 0.28f : (bubbleTint == 2 ? 0.68f : 0.46f);
        float bubbleRatioLight = bubbleTint == 0 ? 0.14f : (bubbleTint == 2 ? 0.36f : 0.24f);

        if (dark) {
            int bg = amoled ? 0xFF000000 : hslColor(h, neutralSat, 0.075f);
            int surfaceLow = amoled ? 0xFF0A0A0E : hslColor(h, neutralSat, 0.105f);
            int surface = amoled ? 0xFF111218 : hslColor(h, neutralSat, 0.135f);
            int surfaceHigh = amoled ? 0xFF1B1D25 : hslColor(h, neutralSat * 1.15f, 0.185f);

            int primary = isMono
                    ? hslColor(222f, 0.10f, contrast == 2 ? 0.34f : 0.28f)
                    : hslColor(h, clamp(baseSat * 1.05f, 0.42f, 0.92f), contrast == 2 ? 0.80f : 0.83f);
            int textAccent = isMono ? hslColor(222f, 0.10f, 0.84f) : primary;
            int onPrimary = isMono
                    ? 0xFFF3F5FA
                    : hslColor(h, clamp(baseSat * 0.85f, 0.30f, 0.75f), 0.18f);
            int primaryContainer = isMono
                    ? hslColor(222f, 0.10f, 0.19f)
                    : hslColor(h, clamp(baseSat * 0.78f, 0.26f, 0.68f), 0.28f);
            int onPrimaryContainer = isMono
                    ? 0xFFE9ECF4
                    : hslColor(h, clamp(baseSat * 0.90f, 0.35f, 0.90f), 0.92f);
            int secondaryContainer = hslColor(h, neutralSat * 1.35f, amoled ? 0.17f : 0.23f);
            int onSecondaryContainer = hslColor(h, neutralSat, 0.91f);
            int ink = hslColor(h, neutralSat * 0.45f, 0.94f);
            int inkMuted = hslColor(h, neutralSat * 0.65f, 0.68f);
            int outline = hslColor(h, neutralSat * 0.9f, amoled ? 0.24f : 0.30f);

            int outBubble = isMono
                    ? (amoled ? 0xFF21242D : 0xFF282B36)
                    : ColorUtils.blendARGB(amoled ? 0xFF1A1A22 : surfaceHigh, primaryContainer, clamp(bubbleRatioDark + 0.25f, 0.35f, 0.95f));
            int outBubbleSel = ColorUtils.blendARGB(outBubble, textAccent, 0.22f);
            int inBubble = amoled ? 0xFF14151C : surface;

            return new TonalScheme(true, amoled, isMono, seed, bg, surface, surfaceLow, surfaceHigh,
                    primary, textAccent, onPrimary, primaryContainer, onPrimaryContainer,
                    secondaryContainer, onSecondaryContainer,
                    ink, inkMuted, outline, outBubble, outBubbleSel, inBubble);
        } else {
            int bg = hslColor(h, neutralSat * 0.85f, 0.975f);
            int surfaceLow = hslColor(h, neutralSat * 0.95f, 0.955f);
            int surface = 0xFFFFFFFF;
            int surfaceHigh = hslColor(h, neutralSat * 1.15f, 0.925f);

            int primary = isMono
                    ? hslColor(222f, 0.10f, 0.32f)
                    : hslColor(h, clamp(baseSat * 1.05f, 0.36f, 0.84f), contrast == 2 ? 0.40f : 0.44f);
            int textAccent = primary;
            int onPrimary = 0xFFFFFFFF;
            int primaryContainer = isMono
                    ? hslColor(222f, 0.08f, 0.89f)
                    : hslColor(h, clamp(baseSat * 0.92f, 0.32f, 0.86f), 0.90f);
            int onPrimaryContainer = isMono
                    ? 0xFF1C1F26
                    : hslColor(h, clamp(baseSat * 0.90f, 0.32f, 0.80f), 0.18f);
            int secondaryContainer = hslColor(h, neutralSat * 1.25f, 0.91f);
            int onSecondaryContainer = hslColor(h, neutralSat, 0.18f);
            int ink = hslColor(h, neutralSat * 0.6f, 0.12f);
            int inkMuted = hslColor(h, neutralSat * 0.7f, 0.38f);
            int outline = hslColor(h, neutralSat * 0.8f, 0.82f);

            int outBubble = ColorUtils.blendARGB(0xFFFFFFFF, primaryContainer, clamp(bubbleRatioLight + 0.55f, 0.48f, 1.0f));
            int outBubbleSel = ColorUtils.blendARGB(outBubble, primary, 0.18f);
            int inBubble = 0xFFFFFFFF;

            return new TonalScheme(false, false, isMono, seed, bg, surface, surfaceLow, surfaceHigh,
                    primary, textAccent, onPrimary, primaryContainer, onPrimaryContainer,
                    secondaryContainer, onSecondaryContainer,
                    ink, inkMuted, outline, outBubble, outBubbleSel, inBubble);
        }
    }

    private static int hslColor(float h, float s, float l) {
        return ColorUtils.HSLToColor(new float[]{h, clamp(s, 0f, 1f), clamp(l, 0f, 1f)});
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /**
     * Remaps Telegram UI keys smoothly onto active Material You 3 tonal scheme.
     */
    public static int mapColor(int key, int originalColor) {
        if (!isEnabled()) {
            return originalColor;
        }
        final TonalScheme s = scheme();

        if (key == Theme.key_actionBarDefault) {
            return s.dark ? (s.amoled ? 0xFF000000 : s.surfaceLow) : s.surface;
        }
        if (key == Theme.key_actionBarDefaultTitle
                || key == Theme.key_actionBarDefaultIcon) {
            return s.ink;
        }
        if (key == Theme.key_profile_actionBackground) {
            return s.dark ? (s.amoled ? 0xFF20222A : s.surfaceHigh) : s.surfaceHigh;
        }
        if (key == Theme.key_profile_actionPressedBackground) {
            return ColorUtils.blendARGB(s.surfaceHigh, s.textAccent, 0.24f);
        }
        if (key == Theme.key_profile_actionIcon) {
            return s.ink;
        }
        if (key == Theme.key_chats_actionBackground
                || key == Theme.key_chats_actionPressedBackground
                || key == Theme.key_switchTrackChecked
                || key == Theme.key_checkboxSquareCheck
                || key == Theme.key_checkboxSquareBackground
                || key == Theme.key_featuredStickers_addButton
                || key == Theme.key_chats_unreadCounter
                || key == Theme.key_telegram_color) {
            return s.primary;
        }
        if (key == Theme.key_windowBackgroundWhiteBlueText
                || key == Theme.key_windowBackgroundWhiteBlueText2
                || key == Theme.key_windowBackgroundWhiteBlueText4
                || key == Theme.key_windowBackgroundWhiteValueText
                || key == Theme.key_windowBackgroundWhiteBlueHeader
                || key == Theme.key_chats_nameArchived
                || key == Theme.key_avatar_actionBarSelectorBlue
                || key == Theme.key_glass_tabSelected
                || key == Theme.key_glass_tabSelectedText) {
            return s.textAccent;
        }
        if (key == Theme.key_windowBackgroundGray) {
            return s.bg;
        }
        if (key == Theme.key_windowBackgroundWhite
                || key == Theme.key_dialogBackground
                || key == Theme.key_chats_menuBackground) {
            return s.amoled ? s.bg : s.surface;
        }
        if (key == Theme.key_dialogBackgroundGray) {
            return s.surfaceLow;
        }
        if (key == Theme.key_chat_messagePanelBackground) {
            return s.amoled ? 0xFF0B0B10 : s.surface;
        }
        if (key == Theme.key_chat_inBubble) {
            return s.inBubble;
        }
        if (key == Theme.key_chat_inBubbleSelected) {
            return ColorUtils.blendARGB(s.inBubble, s.primary, 0.14f);
        }
        if (key == Theme.key_chat_outBubble
                || key == Theme.key_chat_outBubbleGradient1
                || key == Theme.key_chat_outBubbleGradient2
                || key == Theme.key_chat_outBubbleGradient3) {
            return s.outBubble;
        }
        if (key == Theme.key_chat_outBubbleSelected) {
            return s.outBubbleSelected;
        }
        if (key == Theme.key_divider) {
            return ColorUtils.setAlphaComponent(s.outline, s.dark ? 90 : 120);
        }
        if (key == Theme.key_switchTrack) {
            return s.surfaceHigh;
        }
        if (key == Theme.key_windowBackgroundWhiteBlackText) {
            return s.ink;
        }
        if (key == Theme.key_windowBackgroundWhiteGrayText
                || key == Theme.key_windowBackgroundWhiteGrayText2
                || key == Theme.key_windowBackgroundWhiteGrayText3) {
            return s.inkMuted;
        }
        return originalColor;
    }

    /**
     * Switches Telegram's day/night base theme if needed and pushes an instant live theme reload.
     */
    public static void applySurfaceModeAndRefresh(BaseFragment fragment) {
        invalidateCache();
        try {
            int mode = HerPrefs.themeSurfaceMode();
            boolean currentlyDark = Theme.isCurrentThemeDark();
            if (mode == HerPrefs.SURFACE_LIGHT && currentlyDark) {
                Theme.ThemeInfo day = Theme.getTheme("Blue");
                if (day == null) day = Theme.getTheme("Day");
                if (day != null) Theme.applyTheme(day, false);
            } else if ((mode == HerPrefs.SURFACE_DARK || mode == HerPrefs.SURFACE_AMOLED) && !currentlyDark) {
                Theme.ThemeInfo night = Theme.getTheme("Night");
                if (night == null) night = Theme.getTheme("Dark Blue");
                if (night != null) Theme.applyTheme(night, true);
            }
        } catch (Throwable ignored) {
        }
        applyLiveRefresh(fragment);
    }

    public static void applyLiveRefresh(BaseFragment fragment) {
        invalidateCache();
        try {
            Theme.applyCommonTheme();
            if (ApplicationLoader.applicationContext != null) {
                Theme.reloadAllResources(ApplicationLoader.applicationContext);
            }
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
        } catch (Throwable ignored) {
        }
        if (fragment != null && fragment.getParentLayout() != null) {
            fragment.getParentLayout().rebuildAllFragmentViews(true, true);
        }
    }

    /**
     * Compact shareable preset code: HGTHEME:HEX:SURFACE:CONTRAST:SHAPE:NAV:FADE:COMPACT:RAD:FONT:TINT
     */
    public static String exportPresetCode() {
        return String.format(java.util.Locale.US,
                "HGTHEME:%06X:%d:%d:%d:%d:%d:%d:%d:%d:%d",
                (HerPrefs.themeSeed() & 0xFFFFFF),
                HerPrefs.themeSurfaceMode(),
                HerPrefs.themeContrast(),
                HerPrefs.avatarShape(),
                HerPrefs.navBarStyle(),
                HerPrefs.hideBottomFade() ? 1 : 0,
                HerPrefs.compactTabs() ? 1 : 0,
                SharedConfig.bubbleRadius,
                SharedConfig.fontSize,
                HerPrefs.bubbleTintStrength());
    }

    public static boolean importPresetCode(String raw) {
        if (TextUtils.isEmpty(raw)) return false;
        String clean = raw.trim();
        int idx = clean.indexOf("HGTHEME:");
        if (idx < 0) return false;
        String[] parts = clean.substring(idx).split(":");
        if (parts.length < 7) return false;
        try {
            int seed = (int) Long.parseLong("FF" + parts[1].replace("#", ""), 16);
            HerPrefs.setVioletTheme(true);
            HerPrefs.setUseWallpaperMonet(false);
            HerPrefs.setThemeSeed(seed);
            HerPrefs.setThemeSurfaceMode(Integer.parseInt(parts[2]));
            HerPrefs.setThemeContrast(Integer.parseInt(parts[3]));
            HerPrefs.setAvatarShape(Integer.parseInt(parts[4]));
            HerPrefs.setNavBarStyle(Integer.parseInt(parts[5]));
            HerPrefs.setHideBottomFade(Integer.parseInt(parts[6]) != 0);
            if (parts.length > 7) HerPrefs.setCompactTabs(Integer.parseInt(parts[7]) != 0);
            if (parts.length > 8) {
                SharedConfig.bubbleRadius = Math.max(2, Math.min(26, Integer.parseInt(parts[8])));
            }
            if (parts.length > 9) {
                int fs = Math.max(12, Math.min(22, Integer.parseInt(parts[9])));
                SharedConfig.fontSize = fs;
                SharedConfig.fontSizeIsDefault = false;
                SharedConfig.ivFontSize = fs;
            }
            if (parts.length > 10) {
                HerPrefs.setBubbleTintStrength(Integer.parseInt(parts[10]));
            }
            SharedConfig.saveConfig();
            invalidateCache();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Full configuration backup string (theme + features + all custom plugins): HERBACKUP:...
     */
    public static String exportFullBackup() {
        try {
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("v", 24);
            root.put("theme", exportPresetCode());
            root.put("noAds", HerPrefs.noSponsoredAds());
            root.put("noProx", HerPrefs.disableProximityPause());
            root.put("dtap", HerPrefs.doubleTapAction());
            root.put("hdPhoto", HerPrefs.hdPhotoQuality());
            root.put("ghostStories", HerPrefs.ghostStories());
            root.put("silentSend", HerPrefs.silentSendDefault());
            root.put("toastDel", HerPrefs.toastOnDelete());
            root.put("font", HerPrefs.activeFontStyle());
            root.put("hideStories", HerPrefs.hideStories());
            root.put("noNextCh", HerPrefs.disableNextChannel());
            root.put("sec", HerPrefs.showSeconds());
            root.put("stealth", HerPrefs.stealthRead());
            root.put("hideTyp", HerPrefs.hideTyping());
            root.put("antiDel", HerPrefs.antiDelete());
            root.put("antiDelGray", HerPrefs.antiDeleteGrayStyle());
            root.put("editHist", HerPrefs.editHistory());
            root.put("plugins", new org.json.JSONArray(HerPlugins.exportAllCustomJson()));
            String b64 = android.util.Base64.encodeToString(
                    root.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    android.util.Base64.URL_SAFE | android.util.Base64.NO_WRAP | android.util.Base64.NO_PADDING);
            return "HERBACKUP:" + b64;
        } catch (Throwable ignored) {
            return exportPresetCode();
        }
    }

    public static boolean importFullBackup(String raw) {
        if (TextUtils.isEmpty(raw)) return false;
        String clean = raw.trim();
        int idx = clean.indexOf("HERBACKUP:");
        if (idx < 0) return false;
        try {
            String b64 = clean.substring(idx + 10).trim();
            String json = new String(android.util.Base64.decode(b64, android.util.Base64.URL_SAFE | android.util.Base64.NO_WRAP),
                    java.nio.charset.StandardCharsets.UTF_8);
            org.json.JSONObject o = new org.json.JSONObject(json);
            if (o.has("theme")) importPresetCode(o.optString("theme"));
            if (o.has("noAds")) HerPrefs.setNoSponsoredAds(o.optBoolean("noAds"));
            if (o.has("noProx")) HerPrefs.setDisableProximityPause(o.optBoolean("noProx"));
            if (o.has("dtap")) HerPrefs.setDoubleTapAction(o.optInt("dtap"));
            if (o.has("hdPhoto")) HerPrefs.setHdPhotoQuality(o.optBoolean("hdPhoto"));
            if (o.has("ghostStories")) HerPrefs.setGhostStories(o.optBoolean("ghostStories"));
            if (o.has("silentSend")) HerPrefs.setSilentSendDefault(o.optBoolean("silentSend"));
            if (o.has("toastDel")) HerPrefs.setToastOnDelete(o.optBoolean("toastDel"));
            if (o.has("font")) HerPrefs.setActiveFontStyle(o.optInt("font"));
            if (o.has("hideStories")) HerPrefs.setHideStories(o.optBoolean("hideStories"));
            if (o.has("noNextCh")) HerPrefs.setDisableNextChannel(o.optBoolean("noNextCh"));
            if (o.has("sec")) HerPrefs.setShowSeconds(o.optBoolean("sec"));
            if (o.has("stealth")) HerPrefs.setStealthRead(o.optBoolean("stealth"));
            if (o.has("hideTyp")) HerPrefs.setHideTyping(o.optBoolean("hideTyp"));
            if (o.has("antiDel")) HerPrefs.setAntiDelete(o.optBoolean("antiDel"));
            if (o.has("antiDelGray")) HerPrefs.setAntiDeleteGrayStyle(o.optBoolean("antiDelGray"));
            if (o.has("editHist")) HerPrefs.setEditHistory(o.optBoolean("editHist"));
            if (o.has("plugins")) {
                org.json.JSONArray arr = o.optJSONArray("plugins");
                if (arr != null) HerPlugins.importAllFromBackupJson(arr.toString());
            }
            invalidateCache();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
