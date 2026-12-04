/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.browser.Browser;
import org.telegram.SQLite.SQLiteCursor;
import org.telegram.ui.Components.LayoutHelper;

import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local daily chat streaks (async DB backfill, zero UI-thread SQLite stalls)
 * + HerMax Kitty Companion sheet.
 */
public final class HerStreaks {

    private static final Map<String, Integer> CACHE = new ConcurrentHashMap<>();
    private static final Set<String> LOADING = Collections.synchronizedSet(new HashSet<>());

    private HerStreaks() {
    }

    public static int streakDays(int account, long dialogId) {
        if (!HerPrefs.streaksEnabled() || dialogId <= 0) {
            return 0;
        }
        String key = account + ":" + dialogId;
        Integer cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        long today = epochDayNow();
        long lastDay = HerPrefs.prefs().getLong("streak_last_day_" + key, 0L);
        int stored = HerPrefs.prefs().getInt("streak_days_" + key, 0);
        if (stored > 0 && lastDay >= today - 1) {
            CACHE.put(key, stored);
            return stored;
        }
        CACHE.put(key, 0);
        if (LOADING.add(key)) {
            MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() -> {
                int computed = 0;
                try {
                    SQLiteCursor cursor = MessagesStorage.getInstance(account).getDatabase().queryFinalized(
                            "SELECT date FROM messages_v2 WHERE uid = ? AND out = 0 ORDER BY date DESC LIMIT 40", dialogId);
                    boolean hasYesterday = false;
                    boolean hasToday = false;
                    while (cursor.next()) {
                        long msgDay = cursor.intValue(0) / 86400L;
                        if (msgDay == today) hasToday = true;
                        else if (msgDay == today - 1) hasYesterday = true;
                    }
                    cursor.dispose();
                    if (hasToday || hasYesterday) {
                        int prev = HerPrefs.prefs().getInt("streak_days_" + key, 0);
                        computed = prev > 0 ? prev : (hasToday && hasYesterday ? 2 : 1);
                    }
                } catch (Throwable ignored) {
                }
                CACHE.put(key, computed);
            });
        }
        return 0;
    }

    public static void bumpActivityToday(int account, long dialogId) {
        if (!HerPrefs.streaksEnabled() || dialogId <= 0) return;
        String key = account + ":" + dialogId;
        long today = epochDayNow();
        long prev = HerPrefs.prefs().getLong("streak_last_day_" + key, 0L);
        if (prev == today) return;
        int cur = HerPrefs.prefs().getInt("streak_days_" + key, 0);
        int next = (prev == today - 1) ? cur + 1 : 1;
        HerPrefs.prefs().edit()
                .putLong("streak_last_day_" + key, today)
                .putInt("streak_days_" + key, next)
                .apply();
        CACHE.put(key, next);
    }

    public static String badgeText(int account, long dialogId) {
        int days = streakDays(account, dialogId);
        return days >= 2 ? (" · " + days + "д") : "";
    }

    public static void showStreakDialog(Context context, int account, long dialogId, String peerName) {
        if (context == null) return;
        int days = streakDays(account, dialogId);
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
        card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(20), AndroidUtilities.dp(22), AndroidUtilities.dp(18));

        ImageView kitty = new ImageView(context);
        kitty.setScaleType(ImageView.ScaleType.FIT_CENTER);
        HerKittyVault.loadAsync(days >= 3 ? HerKittyVault.CARDS[1].assetName : HerKittyVault.CARDS[0].assetName, kitty);
        card.addView(kitty, LayoutHelper.createLinear(132, 132, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));
        kitty.setOnClickListener(v -> HerKittyVault.playSoftPurr());

        TextView title = new TextView(context);
        title.setText(days > 0 ? "Серия с " + peerName + ": " + days + " дн." : "Начните серию с " + peerName);
        title.setTextColor(pal.ink);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        title.setTypeface(AndroidUtilities.bold());
        title.setGravity(Gravity.CENTER);
        card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        TextView desc = new TextView(context);
        desc.setText("Общайтесь каждый день — котик HerMax растёт и мурчит вместе с вашей серией сообщений.");
        desc.setTextColor(pal.inkMuted);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        desc.setGravity(Gravity.CENTER);
        card.addView(desc, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        TextView btn = new TextView(context);
        btn.setText(HerBrand.CHANNEL_HANDLE);
        btn.setTextColor(pal.onAccent);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(HerDesign.pill(pal.accent));
        btn.setOnClickListener(v -> {
            dialog.dismiss();
            Browser.openUrl(context, HerBrand.CHANNEL_URL);
        });
        card.addView(btn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 42));

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(304), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
        HerKittyVault.playSoftPurr();
    }

    private static long epochDayNow() {
        Calendar cal = Calendar.getInstance();
        return cal.getTimeInMillis() / 86400000L;
    }
}
