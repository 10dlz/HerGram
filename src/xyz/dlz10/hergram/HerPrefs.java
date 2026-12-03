/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/**
 * Clean key-value storage for all HerGram preferences.
 */
public final class HerPrefs {

    private static final String FILE = "hergram_settings_v2";

    public static final int SHAPE_CIRCLE = 0;
    public static final int SHAPE_SQUIRCLE = 1;
    public static final int SHAPE_SCALLOP = 2;
    public static final int SHAPE_PILL = 3;
    public static final int SHAPE_HEX = 4;
    public static final int SHAPE_CRYSTAL = 5;
    public static final int SHAPE_HEART = 6;
    public static final int SHAPE_STAR = 7;

    private HerPrefs() {
    }

    public static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean violetTheme() {
        return prefs().getBoolean("ui_violet_theme", true);
    }

    public static void setVioletTheme(boolean on) {
        prefs().edit().putBoolean("ui_violet_theme", on).apply();
    }

    public static int themeSeed() {
        return prefs().getInt("ui_theme_seed", 0xFF633FA8);
    }

    public static void setThemeSeed(int color) {
        prefs().edit().putInt("ui_theme_seed", color).apply();
    }

    public static int bubbleTintStrength() {
        return prefs().getInt("ui_bubble_tint", 1);
    }

    public static void setBubbleTintStrength(int level) {
        prefs().edit().putInt("ui_bubble_tint", Math.max(0, Math.min(2, level))).apply();
    }

    public static boolean useWallpaperMonet() {
        return prefs().getBoolean("ui_use_monet", false);
    }

    public static void setUseWallpaperMonet(boolean on) {
        prefs().edit().putBoolean("ui_use_monet", on).apply();
    }

    public static boolean glassTabLens() {
        return prefs().getBoolean("ui_glass_tab_lens", true);
    }

    public static void setGlassTabLens(boolean on) {
        prefs().edit().putBoolean("ui_glass_tab_lens", on).apply();
    }

    public static int glassChromaticLevel() {
        return prefs().getInt("ui_glass_chromatic", 1);
    }

    public static void setGlassChromaticLevel(int level) {
        prefs().edit().putInt("ui_glass_chromatic", Math.max(0, Math.min(2, level))).apply();
    }

    public static int avatarShape() {
        return prefs().getInt("ui_avatar_shape", SHAPE_CIRCLE);
    }

    public static void setAvatarShape(int shape) {
        prefs().edit().putInt("ui_avatar_shape", shape).apply();
    }

    public static boolean antiDelete() {
        return prefs().getBoolean("chat_anti_delete", true);
    }

    public static void setAntiDelete(boolean on) {
        prefs().edit().putBoolean("chat_anti_delete", on).apply();
    }

    public static boolean antiDeleteGrayStyle() {
        return prefs().getBoolean("chat_anti_delete_gray", true);
    }

    public static void setAntiDeleteGrayStyle(boolean on) {
        prefs().edit().putBoolean("chat_anti_delete_gray", on).apply();
    }

    public static boolean editHistory() {
        return prefs().getBoolean("chat_edit_history", true);
    }

    public static void setEditHistory(boolean on) {
        prefs().edit().putBoolean("chat_edit_history", on).apply();
    }

    public static boolean smoothEdits() {
        return prefs().getBoolean("chat_smooth_edits", true);
    }

    public static void setSmoothEdits(boolean on) {
        prefs().edit().putBoolean("chat_smooth_edits", on).apply();
    }

    public static boolean showEditCount() {
        return prefs().getBoolean("chat_show_edit_count", true);
    }

    public static void setShowEditCount(boolean on) {
        prefs().edit().putBoolean("chat_show_edit_count", on).apply();
    }

    public static boolean cleanShareLinks() {
        return prefs().getBoolean("chat_clean_links", true);
    }

    public static void setCleanShareLinks(boolean on) {
        prefs().edit().putBoolean("chat_clean_links", on).apply();
    }

    public static boolean confirmCalls() {
        return prefs().getBoolean("chat_confirm_calls", false);
    }

    public static void setConfirmCalls(boolean on) {
        prefs().edit().putBoolean("chat_confirm_calls", on).apply();
    }

    public static boolean showPeerIdInProfile() {
        return prefs().getBoolean("profile_show_peer_id", true);
    }

    public static void setShowPeerIdInProfile(boolean on) {
        prefs().edit().putBoolean("profile_show_peer_id", on).apply();
    }

    public static boolean hideAllChatsTab() {
        return prefs().getBoolean("chat_hide_all_tab", false);
    }

    public static void setHideAllChatsTab(boolean on) {
        prefs().edit().putBoolean("chat_hide_all_tab", on).apply();
    }

    public static int inputMaxLinesRaw() {
        return prefs().getInt("chat_input_lines", 6);
    }

    public static int inputMaxLines() {
        int val = inputMaxLinesRaw();
        return val <= 0 ? Integer.MAX_VALUE : val;
    }

    public static void setInputMaxLines(int lines) {
        prefs().edit().putInt("chat_input_lines", lines).apply();
    }

    public static float inputTextSize() {
        return prefs().getFloat("chat_input_sp", 18f);
    }

    public static void setInputTextSize(float sp) {
        prefs().edit().putFloat("chat_input_sp", sp).apply();
    }

    public static boolean streaksEnabled() {
        return prefs().getBoolean("social_streaks", true);
    }

    public static void setStreaksEnabled(boolean on) {
        prefs().edit().putBoolean("social_streaks", on).apply();
    }

    public static boolean kittyCompanion() {
        return prefs().getBoolean("social_kitty_companion", true);
    }

    public static void setKittyCompanion(boolean on) {
        prefs().edit().putBoolean("social_kitty_companion", on).apply();
    }

    public static boolean musicTab() {
        return prefs().getBoolean("media_music_tab", true);
    }

    public static void setMusicTab(boolean on) {
        prefs().edit().putBoolean("media_music_tab", on).apply();
    }

    public static boolean streamerHidePhone() {
        return prefs().getBoolean("privacy_hide_phone", false);
    }

    public static void setStreamerHidePhone(boolean on) {
        prefs().edit().putBoolean("privacy_hide_phone", on).apply();
    }

    public static boolean streamerHideUsername() {
        return prefs().getBoolean("privacy_hide_username", false);
    }

    public static void setStreamerHideUsername(boolean on) {
        prefs().edit().putBoolean("privacy_hide_username", on).apply();
    }

    public static boolean blockScreenshots() {
        return prefs().getBoolean("privacy_block_screenshots", false);
    }

    public static void setBlockScreenshots(boolean on) {
        prefs().edit().putBoolean("privacy_block_screenshots", on).apply();
    }

    public static boolean stealthRead() {
        return prefs().getBoolean("privacy_stealth_read", false);
    }

    public static void setStealthRead(boolean on) {
        prefs().edit().putBoolean("privacy_stealth_read", on).apply();
    }

    public static boolean hideTyping() {
        return prefs().getBoolean("privacy_hide_typing", false);
    }

    public static void setHideTyping(boolean on) {
        prefs().edit().putBoolean("privacy_hide_typing", on).apply();
    }

    public static boolean hideVoiceListenAck() {
        return prefs().getBoolean("privacy_hide_voice_listen", false);
    }

    public static void setHideVoiceListenAck(boolean on) {
        prefs().edit().putBoolean("privacy_hide_voice_listen", on).apply();
    }

    public static boolean confirmStickers() {
        return prefs().getBoolean("privacy_confirm_stickers", false);
    }

    public static void setConfirmStickers(boolean on) {
        prefs().edit().putBoolean("privacy_confirm_stickers", on).apply();
    }

    public static boolean channelInviteShown() {
        return prefs().getBoolean("onboarding_herdlz10_shown", false);
    }

    public static void setChannelInviteShown(boolean shown) {
        prefs().edit().putBoolean("onboarding_herdlz10_shown", shown).apply();
    }

    public static boolean autoUpdateCheck() {
        return prefs().getBoolean("updates_auto", true);
    }

    public static void setAutoUpdateCheck(boolean on) {
        prefs().edit().putBoolean("updates_auto", on).apply();
    }

    public static boolean isOwnerAccount(long uid) {
        return uid != 0 && prefs().getLong("owner_override_uid", 0L) == uid;
    }
}
