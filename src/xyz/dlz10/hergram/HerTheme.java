/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.graphics.Color;
import android.os.Build;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;

/**
 * Dynamic HerMax Material You 3 + Android 12+ Monet tinting layer integrated with Theme.getColor().
 */
public final class HerTheme {

    public static final int[] SEEDS = {
            0xFF633FA8, // HerMax Violet
            0xFF4C3384, // Midnight Plum
            0xFF8E6FE6, // Soft Lavender
            0xFF2B6CB0, // Ocean Sapphire
            0xFFC94A8C, // Sakura Pink
            0xFF1F7A6E, // Emerald Dusk
            0xFF0F8B9D, // Cyber Cyan
            0xFFB83B5E, // Crimson Ruby
            0xFFC87A28, // Solar Amber
            0xFF565866  // Graphite Mono
    };

    public static final String[] SEED_NAMES = {
            "HerMax Фиолет",
            "Полуночная слива",
            "Лаванда",
            "Океан",
            "Сакура",
            "Изумруд",
            "Кибер-циан",
            "Рубин",
            "Янтарь",
            "Моно-графит"
    };

    private static volatile int cachedWallpaperSeed;
    private static volatile long lastWallpaperReadMs;

    private HerTheme() {
    }

    public static boolean isEnabled() {
        return HerPrefs.violetTheme();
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

    /**
     * Remaps primary Telegram accent/surface keys smoothly onto active Material You seed.
     */
    public static int mapColor(int key, int originalColor) {
        if (!isEnabled()) {
            return originalColor;
        }
        final int seed = activeSeed();
        final boolean dark = Theme.isCurrentThemeDark();
        final int accent = dark ? blendToLight(seed, 0.56f) : seed;
        final int tintLevel = HerPrefs.bubbleTintStrength();
        final float darkRatio = tintLevel == 0 ? 0.30f : (tintLevel == 2 ? 0.72f : 0.48f);
        final float lightRatio = tintLevel == 0 ? 0.16f : (tintLevel == 2 ? 0.42f : 0.26f);

        final int surfaceDeep = dark ? ColorUtils.blendARGB(0xFF110E19, seed, 0.14f) : Color.WHITE;
        final int cardBg = dark ? ColorUtils.blendARGB(0xFF1C172B, seed, 0.16f) : ColorUtils.blendARGB(0xFFFFFFFF, seed, 0.05f);

        if (key == Theme.key_actionBarDefault
                || key == Theme.key_chats_actionBackground
                || key == Theme.key_chats_actionPressedBackground
                || key == Theme.key_switchTrackChecked
                || key == Theme.key_checkboxSquareCheck
                || key == Theme.key_featuredStickers_addButton
                || key == Theme.key_profile_actionBackground
                || key == Theme.key_windowBackgroundWhiteBlueText
                || key == Theme.key_windowBackgroundWhiteBlueText2
                || key == Theme.key_windowBackgroundWhiteBlueText4
                || key == Theme.key_windowBackgroundWhiteValueText
                || key == Theme.key_windowBackgroundWhiteBlueHeader
                || key == Theme.key_chats_nameArchived
                || key == Theme.key_chats_unreadCounter
                || key == Theme.key_avatar_actionBarSelectorBlue) {
            return accent;
        }
        if (key == Theme.key_windowBackgroundGray) {
            return dark ? surfaceDeep : ColorUtils.blendARGB(0xFFF3EFFB, seed, 0.06f);
        }
        if (key == Theme.key_windowBackgroundWhite) {
            return cardBg;
        }
        if (key == Theme.key_chat_outBubble || key == Theme.key_chat_outBubbleGradient1) {
            return dark ? ColorUtils.blendARGB(0xFF2B1F48, seed, darkRatio) : ColorUtils.blendARGB(0xFFEDE4FF, seed, lightRatio);
        }
        if (key == Theme.key_chat_outBubbleSelected) {
            return dark ? ColorUtils.blendARGB(0xFF3A2963, seed, Math.min(0.85f, darkRatio + 0.10f))
                    : ColorUtils.blendARGB(0xFFDDCBFF, seed, Math.min(0.60f, lightRatio + 0.12f));
        }
        return originalColor;
    }

    private static int blendToLight(int base, float ratio) {
        return ColorUtils.blendARGB(base, 0xFFEADFFF, ratio);
    }
}
