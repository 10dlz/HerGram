/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Local persistent Deleted Messages Guard (AyuGram 2.1) with rich deleted-message vault
 * and desaturated gray rendering support.
 */
public final class HerAntiDelete {

    public static final class DeletedEntry {
        public final String key;
        public final int account;
        public final long dialogId;
        public final int msgId;
        public final String chatTitle;
        public final String sender;
        public final String text;
        public final long atMs;

        DeletedEntry(String key, int account, long dialogId, int msgId,
                     String chatTitle, String sender, String text, long atMs) {
            this.key = key;
            this.account = account;
            this.dialogId = dialogId;
            this.msgId = msgId;
            this.chatTitle = chatTitle;
            this.sender = sender;
            this.text = text;
            this.atMs = atMs;
        }
    }

    private static final String FILE = "hergram_deleted_ids.json";
    private static final String LOG_FILE = "hergram_deleted_log.json";
    private static final int MAX_ENTRIES = 6000;
    private static final int MAX_LOG = 500;
    private static final Set<String> DELETED_KEYS = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final Map<String, DeletedEntry> DELETED_LOG = Collections.synchronizedMap(new LinkedHashMap<>());
    private static volatile boolean loaded;
    private static Paint deletedLayerPaint;

    private HerAntiDelete() {
    }

    public static void loadIfNeeded() {
        if (loaded) return;
        loaded = true;
        try {
            File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
            if (f.exists()) {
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
            }
        } catch (Throwable ignored) {
        }
        try {
            File lf = new File(ApplicationLoader.applicationContext.getFilesDir(), LOG_FILE);
            if (lf.exists()) {
                byte[] data = new byte[(int) lf.length()];
                try (FileInputStream in = new FileInputStream(lf)) {
                    int read = in.read(data);
                    if (read > 0) {
                        JSONArray arr = new JSONArray(new String(data, 0, read, StandardCharsets.UTF_8));
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o == null) continue;
                            String key = o.optString("k", "");
                            if (TextUtils.isEmpty(key)) continue;
                            DELETED_LOG.put(key, new DeletedEntry(
                                    key,
                                    o.optInt("a", 0),
                                    o.optLong("d", 0L),
                                    o.optInt("m", 0),
                                    o.optString("c", "Чат"),
                                    o.optString("s", ""),
                                    o.optString("t", ""),
                                    o.optLong("ts", 0L)
                            ));
                        }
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

    /**
     * Captures readable chat/sender/text metadata for an archived deleted MessageObject.
     */
    public static void recordDeletedObject(int account, MessageObject obj) {
        if (!HerPrefs.antiDelete() || obj == null || obj.getId() <= 0) {
            return;
        }
        loadIfNeeded();
        long dialogId = obj.getDialogId();
        int msgId = obj.getId();
        String k = key(account, dialogId, msgId);

        String chatTitle = "";
        try {
            chatTitle = DialogObject.getName(account, dialogId);
        } catch (Throwable ignored) {
        }
        if (TextUtils.isEmpty(chatTitle)) {
            chatTitle = "Чат " + dialogId;
        }

        String sender = "";
        try {
            if (obj.isOut()) {
                sender = "Вы";
            } else {
                long sid = obj.getSenderId();
                if (sid != 0) {
                    sender = DialogObject.getName(account, sid);
                }
            }
        } catch (Throwable ignored) {
        }
        if (TextUtils.isEmpty(sender)) {
            sender = chatTitle;
        }

        String text = "";
        if (obj.messageText != null) {
            text = obj.messageText.toString().trim();
        }
        if (TextUtils.isEmpty(text) && obj.caption != null) {
            text = obj.caption.toString().trim();
        }
        if (TextUtils.isEmpty(text) && obj.messageOwner != null && obj.messageOwner.message != null) {
            text = obj.messageOwner.message.trim();
        }
        if (TextUtils.isEmpty(text)) {
            text = "[Медиа / стикер / вложение]";
        } else if (text.length() > 360) {
            text = text.substring(0, 357) + "…";
        }

        synchronized (DELETED_KEYS) {
            DELETED_KEYS.add(k);
            while (DELETED_KEYS.size() > MAX_ENTRIES) {
                String oldest = DELETED_KEYS.iterator().next();
                DELETED_KEYS.remove(oldest);
            }
        }
        synchronized (DELETED_LOG) {
            DELETED_LOG.remove(k);
            DELETED_LOG.put(k, new DeletedEntry(k, account, dialogId, msgId, chatTitle, sender, text, System.currentTimeMillis()));
            while (DELETED_LOG.size() > MAX_LOG) {
                String oldest = DELETED_LOG.keySet().iterator().next();
                DELETED_LOG.remove(oldest);
            }
        }
        flushAsync();
        HerFocusTracker.recordDeletedIntercepted(1);
        maybeToastDeleted(chatTitle, sender);
    }

    private static volatile long lastToastMs;

    private static void maybeToastDeleted(String chatTitle, String sender) {
        if (!HerPrefs.toastOnDelete()) return;
        long now = System.currentTimeMillis();
        if (now - lastToastMs < 2500L) return;
        lastToastMs = now;
        String who = !TextUtils.isEmpty(sender) ? sender : chatTitle;
        AndroidUtilities.runOnUIThread(() -> {
            try {
                if (ApplicationLoader.applicationContext != null) {
                    Toast.makeText(ApplicationLoader.applicationContext,
                            "Удалено (" + who + ") · сохранено в архив", Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static int logCount() {
        loadIfNeeded();
        return DELETED_LOG.size();
    }

    public static List<DeletedEntry> getLogSnapshot() {
        loadIfNeeded();
        ArrayList<DeletedEntry> list = new ArrayList<>();
        synchronized (DELETED_LOG) {
            list.addAll(DELETED_LOG.values());
        }
        Collections.reverse(list);
        return list;
    }

    public static void showArchiveDialog(Context context) {
        if (context == null) return;
        loadIfNeeded();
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

        LinearLayout headRow = new LinearLayout(context);
        headRow.setOrientation(LinearLayout.HORIZONTAL);
        headRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(context);
        titleView.setTextColor(pal.ink);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        titleView.setTypeface(AndroidUtilities.bold());
        headRow.addView(titleView, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        TextView clearBtn = new TextView(context);
        clearBtn.setText("Очистить");
        clearBtn.setTextColor(pal.ink);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        clearBtn.setTypeface(AndroidUtilities.bold());
        clearBtn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        clearBtn.setBackground(HerDesign.pill(pal.surfaceAlt));
        headRow.addView(clearBtn);
        card.addView(headRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        ScrollView scroll = new ScrollView(context);
        LinearLayout listCol = new LinearLayout(context);
        listCol.setOrientation(LinearLayout.VERTICAL);

        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
        Runnable renderRows = () -> {
            listCol.removeAllViews();
            List<DeletedEntry> entries = getLogSnapshot();
            titleView.setText("Архив удалённых (" + entries.size() + ")");
            if (entries.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText("Пока пусто.\nВсе сообщения, удалённые собеседниками при включённом Антиудалении, будут появляться здесь с текстом и именем отправителя.");
                empty.setTextColor(pal.inkMuted);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(24), AndroidUtilities.dp(14), AndroidUtilities.dp(24));
                empty.setBackground(HerDesign.squircle(pal.surfaceAlt, 16));
                listCol.addView(empty, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                return;
            }
            for (DeletedEntry e : entries) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setBackground(HerDesign.outlineSquircle(pal.surfaceAlt, pal.accentDim, 0.7f, 15));
                row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));

                LinearLayout meta = new LinearLayout(context);
                meta.setOrientation(LinearLayout.HORIZONTAL);
                meta.setGravity(Gravity.CENTER_VERTICAL);

                TextView who = new TextView(context);
                String metaText = e.chatTitle;
                if (!TextUtils.isEmpty(e.sender) && !e.sender.equals(e.chatTitle)) {
                    metaText = e.chatTitle + " · " + e.sender;
                }
                who.setText(metaText);
                who.setTextColor(pal.textAccent);
                who.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
                who.setTypeface(AndroidUtilities.bold());
                who.setSingleLine(true);
                who.setEllipsize(TextUtils.TruncateAt.END);
                meta.addView(who, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));

                TextView when = new TextView(context);
                when.setText(e.atMs > 0 ? fmt.format(new Date(e.atMs)) : "");
                when.setTextColor(pal.inkMuted);
                when.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
                meta.addView(when);
                row.addView(meta);

                TextView body = new TextView(context);
                body.setText(e.text);
                body.setTextColor(pal.ink);
                body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                row.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));

                row.setOnClickListener(v -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("HerGram Deleted", e.text));
                            Toast.makeText(context, "Удалённый текст скопирован", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {
                    }
                });

                listCol.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
            }
        };
        renderRows.run();

        clearBtn.setOnClickListener(v -> {
            clearAll();
            renderRows.run();
            Toast.makeText(context, "Архив удалённых очищен", Toast.LENGTH_SHORT).show();
        });

        scroll.addView(listCol);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(340), 0, 0, 0, 10));

        TextView close = new TextView(context);
        close.setText("Закрыть");
        close.setTextColor(pal.onAccent);
        close.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        close.setTypeface(AndroidUtilities.bold());
        close.setGravity(Gravity.CENTER);
        close.setBackground(HerDesign.pill(pal.accent));
        close.setOnClickListener(v -> dialog.dismiss());
        card.addView(close, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 42));

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(336), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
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
        synchronized (DELETED_LOG) {
            DELETED_LOG.clear();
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
            try {
                JSONArray logArr = new JSONArray();
                synchronized (DELETED_LOG) {
                    for (DeletedEntry e : DELETED_LOG.values()) {
                        JSONObject o = new JSONObject();
                        o.put("k", e.key);
                        o.put("a", e.account);
                        o.put("d", e.dialogId);
                        o.put("m", e.msgId);
                        o.put("c", e.chatTitle);
                        o.put("s", e.sender);
                        o.put("t", e.text);
                        o.put("ts", e.atMs);
                        logArr.put(o);
                    }
                }
                File lf = new File(ApplicationLoader.applicationContext.getFilesDir(), LOG_FILE);
                try (FileOutputStream out = new FileOutputStream(lf)) {
                    out.write(logArr.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        });
    }
}
