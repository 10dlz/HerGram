/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Local zero-overhead activity & feature counter for HerGram Studio analytics.
 */
public final class HerFocusTracker {

    private static final String FILE = "hergram_focus_stats_v1";
    private static volatile long sessionStartMs;

    private HerFocusTracker() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    private static String todayKey() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    private static void rollDayIfNeeded(SharedPreferences sp) {
        String today = todayKey();
        if (!today.equals(sp.getString("day", ""))) {
            sp.edit()
                    .putString("day", today)
                    .putInt("sent_today", 0)
                    .putInt("deleted_today", 0)
                    .putInt("plugins_today", 0)
                    .putLong("active_ms_today", 0L)
                    .apply();
        }
    }

    public static void onAppResumed() {
        if (sessionStartMs == 0L) {
            sessionStartMs = System.currentTimeMillis();
        }
    }

    public static void onAppPaused() {
        if (sessionStartMs <= 0L) return;
        long delta = System.currentTimeMillis() - sessionStartMs;
        sessionStartMs = 0L;
        if (delta < 1000L || delta > 6 * 3600_000L) return;
        try {
            SharedPreferences sp = prefs();
            rollDayIfNeeded(sp);
            sp.edit().putLong("active_ms_today", sp.getLong("active_ms_today", 0L) + delta).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordOutgoingMessage(long dialogId) {
        try {
            SharedPreferences sp = prefs();
            rollDayIfNeeded(sp);
            sp.edit().putInt("sent_today", sp.getInt("sent_today", 0) + 1).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordDeletedIntercepted(int count) {
        if (count <= 0) return;
        try {
            SharedPreferences sp = prefs();
            rollDayIfNeeded(sp);
            sp.edit()
                    .putInt("deleted_today", sp.getInt("deleted_today", 0) + count)
                    .putInt("deleted_total", sp.getInt("deleted_total", 0) + count)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordPluginTrigger() {
        try {
            SharedPreferences sp = prefs();
            rollDayIfNeeded(sp);
            sp.edit()
                    .putInt("plugins_today", sp.getInt("plugins_today", 0) + 1)
                    .putInt("plugins_total", sp.getInt("plugins_total", 0) + 1)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static int getSentToday() {
        try {
            SharedPreferences sp = prefs();
            rollDayIfNeeded(sp);
            return sp.getInt("sent_today", 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static int getPluginsTotal() {
        try {
            return prefs().getInt("plugins_total", 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static int getDeletedTotal() {
        try {
            return prefs().getInt("deleted_total", 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static int getMinutesToday() {
        try {
            SharedPreferences sp = prefs();
            rollDayIfNeeded(sp);
            long ms = sp.getLong("active_ms_today", 0L);
            if (sessionStartMs > 0L) {
                ms += Math.max(0L, System.currentTimeMillis() - sessionStartMs);
            }
            return (int) (ms / 60_000L);
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
