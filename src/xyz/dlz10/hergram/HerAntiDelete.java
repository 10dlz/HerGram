/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;

import org.json.JSONArray;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Local persistent Deleted Messages Guard (AyuGram) with desaturated gray rendering support.
 */
public final class HerAntiDelete {

    private static final String FILE = "hergram_deleted_ids.json";
    private static final int MAX_ENTRIES = 6000;
    private static final Set<String> DELETED_KEYS = Collections.synchronizedSet(new LinkedHashSet<>());
    private static volatile boolean loaded;
    private static Paint deletedLayerPaint;

    private HerAntiDelete() {
    }

    public static void loadIfNeeded() {
        if (loaded) return;
        loaded = true;
        try {
            File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
            if (!f.exists()) return;
            byte[] data = new byte[(int) f.length()];
            try (FileInputStream in = new FileInputStream(f)) {
                int read = in.read(data);
                if (read > 0) {
                    JSONArray arr = new JSONArray(new String(data, 0, read, StandardCharsets.UTF_8));
                    for (int i = 0; i < arr.length(); i++) {
                        DELETED_KEYS.add(arr.optString(i));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void recordDeleted(int account, long dialogId, ArrayList<Integer> msgIds) {
        if (!HerPrefs.antiDelete() || msgIds == null || msgIds.isEmpty()) {
            return;
        }
        loadIfNeeded();
        boolean changed = false;
        synchronized (DELETED_KEYS) {
            for (Integer id : msgIds) {
                if (id != null && id > 0) {
                    String k = key(account, dialogId, id);
                    if (DELETED_KEYS.add(k)) {
                        changed = true;
                    }
                }
            }
            while (DELETED_KEYS.size() > MAX_ENTRIES) {
                String oldest = DELETED_KEYS.iterator().next();
                DELETED_KEYS.remove(oldest);
            }
        }
        if (changed) {
            flushAsync();
        }
    }

    public static boolean isDeleted(int account, long dialogId, int msgId) {
        if (!HerPrefs.antiDelete() || msgId <= 0) {
            return false;
        }
        loadIfNeeded();
        return DELETED_KEYS.contains(key(account, dialogId, msgId));
    }

    public static boolean shouldApplyGrayStyle(int account, MessageObject msg) {
        return msg != null && HerPrefs.antiDeleteGrayStyle()
                && isDeleted(account, msg.getDialogId(), msg.getId());
    }

    /**
     * Reusable desaturated + softened Paint for canvas.saveLayer(...) on deleted messages.
     */
    public static Paint getDeletedLayerPaint() {
        if (deletedLayerPaint == null) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(0.18f);
            p.setColorFilter(new ColorMatrixColorFilter(cm));
            p.setAlpha(168); // ~66% opacity — softly grayed & dimmed while keeping text crisp
            deletedLayerPaint = p;
        }
        return deletedLayerPaint;
    }

    public static CharSequence formatDeletedLabel() {
        SpannableStringBuilder sb = new SpannableStringBuilder("удалено · ");
        sb.setSpan(new RelativeSizeSpan(0.92f), 0, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    public static int count() {
        loadIfNeeded();
        return DELETED_KEYS.size();
    }

    public static void clearAll() {
        loadIfNeeded();
        synchronized (DELETED_KEYS) {
            DELETED_KEYS.clear();
        }
        flushAsync();
    }

    private static String key(int account, long dialogId, int msgId) {
        return account + ":" + dialogId + ":" + msgId;
    }

    private static void flushAsync() {
        Utilities.globalQueue.postRunnable(() -> {
            try {
                JSONArray arr = new JSONArray();
                synchronized (DELETED_KEYS) {
                    for (String k : DELETED_KEYS) arr.put(k);
                }
                File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        });
    }
}
