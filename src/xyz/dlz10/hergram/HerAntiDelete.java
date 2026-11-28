/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import org.json.JSONArray;
import org.telegram.messenger.ApplicationLoader;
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
 * Local persistent Deleted Messages Guard — prevents silent deletion when enabled.
 */
public final class HerAntiDelete {

    private static final String FILE = "hergram_deleted_ids.json";
    private static final int MAX_ENTRIES = 4000;
    private static final Set<String> DELETED_KEYS = Collections.synchronizedSet(new LinkedHashSet<>());
    private static volatile boolean loaded;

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
