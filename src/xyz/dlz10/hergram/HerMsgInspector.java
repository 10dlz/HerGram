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
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.ui.Components.LayoutHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Material You 3 Message Inspector + Plugin Decoder modal:
 * Shows exact second timestamp, Msg ID, Dialog ID, sender ID, UTF-8 bytes/chars/words,
 * text SHA-256, and automatically decodes Base64 / HEX / Binary / ROT13 ciphers.
 */
public final class HerMsgInspector {

    private HerMsgInspector() {
    }

    public static void show(Context ctx, MessageObject msg) {
        if (ctx == null || msg == null || msg.messageOwner == null) return;
        HerDesign.Palette pal = HerDesign.palette();

        String rawText = "";
        if (!TextUtils.isEmpty(msg.messageText)) rawText = msg.messageText.toString();
        else if (!TextUtils.isEmpty(msg.caption)) rawText = msg.caption.toString();
        else if (!TextUtils.isEmpty(msg.messageOwner.message)) rawText = msg.messageOwner.message;

        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 28));
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(16));

        TextView pill = new TextView(ctx);
        pill.setText("ИНСПЕКТОР СООБЩЕНИЯ");
        pill.setTextColor(pal.onContainer);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
        pill.setTypeface(AndroidUtilities.bold());
        pill.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
        pill.setBackground(HerDesign.pill(pal.container));
        card.addView(pill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        TextView title = new TextView(ctx);
        title.setText("Сообщение #" + msg.getId());
        title.setTextColor(pal.ink);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19f);
        title.setTypeface(AndroidUtilities.bold());
        card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout rows = new LinearLayout(ctx);
        rows.setOrientation(LinearLayout.VERTICAL);

        String dateStr = msg.messageOwner.date > 0
                ? new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(new Date(msg.messageOwner.date * 1000L))
                : "—";
        addKv(ctx, rows, pal, "Точное время", dateStr);
        addKv(ctx, rows, pal, "Dialog ID / Sender ID", msg.getDialogId() + " / " + msg.getSenderId());

        if (msg.messageOwner.edit_date > 0) {
            String edStr = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(new Date(msg.messageOwner.edit_date * 1000L));
            addKv(ctx, rows, pal, "Отредактировано", edStr);
        }

        if (!TextUtils.isEmpty(rawText)) {
            int bytes = rawText.getBytes(StandardCharsets.UTF_8).length;
            int words = rawText.trim().isEmpty() ? 0 : rawText.trim().split("\\s+").length;
            addKv(ctx, rows, pal, "Статистика текста", rawText.length() + " симв. · " + words + " слов · " + bytes + " Б");
            addKv(ctx, rows, pal, "SHA-256 (текст)", shortSha256(rawText));

            String autoDecoded = HerPlugins.tryAutoDecode(rawText);
            if (!TextUtils.isEmpty(autoDecoded)) {
                addKv(ctx, rows, pal, "Расшифровка плагина", autoDecoded);
            }
        }

        scroll.addView(rows);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(250), 0, 0, 0, 12));

        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        if (!TextUtils.isEmpty(rawText)) {
            final String textCopy = rawText;
            TextView rotBtn = new TextView(ctx);
            rotBtn.setText("ROT13 / Копия");
            rotBtn.setTextColor(pal.ink);
            rotBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
            rotBtn.setTypeface(AndroidUtilities.bold());
            rotBtn.setGravity(Gravity.CENTER);
            rotBtn.setBackground(HerDesign.pill(pal.surfaceAlt));
            rotBtn.setOnClickListener(v -> {
                String out = HerPlugins.tryAutoDecode(textCopy);
                if (out == null) out = "ROT13: " + HerPlugins.rot13(textCopy);
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("HerGram Decode", out));
                Toast.makeText(ctx, out, Toast.LENGTH_LONG).show();
            });
            btnRow.addView(rotBtn, LayoutHelper.createLinear(0, 42, 1f, 0, 0, 8, 0));
        }

        TextView close = new TextView(ctx);
        close.setText("Закрыть");
        close.setTextColor(pal.onAccent);
        close.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        close.setTypeface(AndroidUtilities.bold());
        close.setGravity(Gravity.CENTER);
        close.setBackground(HerDesign.pill(pal.accent));
        close.setOnClickListener(v -> dialog.dismiss());
        btnRow.addView(close, LayoutHelper.createLinear(0, 42, 1f));
        card.addView(btnRow);

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(326), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    private static void addKv(Context ctx, LinearLayout parent, HerDesign.Palette pal, String k, String v) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(HerDesign.squircle(pal.surfaceAlt, 14));
        box.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(9), AndroidUtilities.dp(12), AndroidUtilities.dp(9));

        TextView tk = new TextView(ctx);
        tk.setText(k);
        tk.setTextColor(pal.inkMuted);
        tk.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        tk.setTypeface(AndroidUtilities.bold());
        box.addView(tk);

        TextView tv = new TextView(ctx);
        tv.setText(v);
        tv.setTextColor(pal.ink);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        box.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

        box.setOnClickListener(view -> {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(k, v));
                Toast.makeText(ctx, "Скопировано: " + k, Toast.LENGTH_SHORT).show();
            }
        });
        parent.addView(box, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
    }

    private static String shortSha256(String s) {
        try {
            byte[] dig = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) sb.append(String.format(Locale.US, "%02x", dig[i]));
            return sb.toString() + "…";
        } catch (Throwable ignored) {
            return "—";
        }
    }
}
