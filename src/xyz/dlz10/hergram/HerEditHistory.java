/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local Message Edit History Vault — logs previous versions before edits overwrite them.
 */
public final class HerEditHistory {

    public static final class Revision {
        public final String text;
        public final long atMs;

        Revision(String text, long atMs) {
            this.text = text;
            this.atMs = atMs;
        }
    }

    private static final String FILE = "hergram_edit_history.json";
    private static final ConcurrentHashMap<String, List<Revision>> HISTORY = new ConcurrentHashMap<>();
    private static volatile boolean loaded;

    private HerEditHistory() {
    }

    private static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try {
            File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
            if (!f.exists()) return;
            byte[] buf = new byte[(int) f.length()];
            try (FileInputStream in = new FileInputStream(f)) {
                int n = in.read(buf);
                if (n > 0) {
                    JSONObject root = new JSONObject(new String(buf, 0, n, StandardCharsets.UTF_8));
                    java.util.Iterator<String> keys = root.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        JSONArray arr = root.optJSONArray(k);
                        if (arr == null) continue;
                        List<Revision> revs = new ArrayList<>();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o != null) revs.add(new Revision(o.optString("t", ""), o.optLong("d", 0)));
                        }
                        if (!revs.isEmpty()) HISTORY.put(k, revs);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void captureBeforeEdit(int account, long dialogId, int msgId, String previousText) {
        if (!HerPrefs.editHistory() || msgId <= 0 || TextUtils.isEmpty(previousText)) return;
        ensureLoaded();
        String k = account + ":" + dialogId + ":" + msgId;
        List<Revision> list = HISTORY.computeIfAbsent(k, x -> new ArrayList<>());
        synchronized (list) {
            if (!list.isEmpty() && previousText.equals(list.get(list.size() - 1).text)) {
                return;
            }
            list.add(new Revision(previousText, System.currentTimeMillis()));
            if (list.size() > 25) list.remove(0);
        }
        saveAsync();
    }

    public static List<Revision> get(int account, long dialogId, int msgId) {
        ensureLoaded();
        List<Revision> list = HISTORY.get(account + ":" + dialogId + ":" + msgId);
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    public static boolean hasHistory(MessageObject obj) {
        return obj != null && !get(obj.currentAccount, obj.getDialogId(), obj.getId()).isEmpty();
    }

    public static void showSheet(Context context, MessageObject obj) {
        if (context == null || obj == null) return;
        List<Revision> revs = get(obj.currentAccount, obj.getDialogId(), obj.getId());
        HerDesign.Palette pal = HerDesign.palette();

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 24));
        card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(18), AndroidUtilities.dp(20), AndroidUtilities.dp(16));

        TextView head = new TextView(context);
        head.setText("История изменений (" + revs.size() + ")");
        head.setTextColor(pal.ink);
        head.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        head.setTypeface(AndroidUtilities.bold());
        card.addView(head, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        ScrollView scroll = new ScrollView(context);
        LinearLayout listCol = new LinearLayout(context);
        listCol.setOrientation(LinearLayout.VERTICAL);
        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM HH:mm:ss", Locale.getDefault());

        for (Revision rev : revs) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setBackground(HerDesign.squircle(pal.surfaceAlt, 14));
            row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));

            TextView ts = new TextView(context);
            ts.setText(fmt.format(new Date(rev.atMs)));
            ts.setTextColor(pal.accent);
            ts.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            ts.setTypeface(AndroidUtilities.bold());
            row.addView(ts);

            TextView body = new TextView(context);
            body.setText(rev.text);
            body.setTextColor(pal.ink);
            body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            row.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));

            listCol.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }
        scroll.addView(listCol);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(280)));

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(316), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    private static void saveAsync() {
        Utilities.globalQueue.postRunnable(() -> {
            try {
                JSONObject root = new JSONObject();
                for (String k : HISTORY.keySet()) {
                    List<Revision> revs = HISTORY.get(k);
                    if (revs == null) continue;
                    JSONArray arr = new JSONArray();
                    synchronized (revs) {
                        for (Revision r : revs) {
                            JSONObject o = new JSONObject();
                            o.put("t", r.text);
                            o.put("d", r.atMs);
                            arr.put(o);
                        }
                    }
                    root.put(k, arr);
                }
                File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(root.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        });
    }
}
