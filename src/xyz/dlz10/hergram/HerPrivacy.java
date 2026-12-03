/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Privacy, Streamer Mode & Call Confirmation helpers.
 */
public final class HerPrivacy {

    private HerPrivacy() {
    }

    public static String maskPhone(String phone) {
        if (!HerPrefs.streamerHidePhone() || phone == null || phone.isEmpty()) {
            return phone;
        }
        return "+•• ••• ••• ••••";
    }

    public static String maskUsername(String username) {
        if (!HerPrefs.streamerHideUsername() || username == null || username.isEmpty()) {
            return username;
        }
        return "@••••••••";
    }

    public static void syncWindowSecurity(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        if (HerPrefs.blockScreenshots()) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    public static void runWithCallConfirmation(Context context, String targetTitle, boolean video, Runnable proceed) {
        if (proceed == null) return;
        if (!HerPrefs.confirmCalls() || context == null) {
            proceed.run();
            return;
        }
        String sub = TextUtils.isEmpty(targetTitle)
                ? "Подтвердите вызов (включена защита от случайного нажатия)."
                : "Собеседник: " + targetTitle;
        showConfirmCardDialog(context, video ? "Начать видеозвонок?" : "Позвонить?", sub, video ? "Видео" : "Позвонить", proceed);
    }

    public static void runWithSendConfirmation(Context context, String itemLabel, Runnable proceed) {
        if (proceed == null) return;
        if (context == null) {
            proceed.run();
            return;
        }
        String label = TextUtils.isEmpty(itemLabel) ? "сообщение" : itemLabel;
        showConfirmCardDialog(context,
                "Отправить " + label + "?",
                "Включена защита от случайной отправки одним нажатием.",
                "Отправить",
                proceed);
    }

    private static void showConfirmCardDialog(Context context, String heading, String subText, String confirmText, Runnable proceed) {
        try {
            HerDesign.Palette pal = HerDesign.palette();
            Dialog dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setBackground(HerDesign.squircle(pal.surface, 24));
            card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(16));

            TextView title = new TextView(context);
            title.setText(heading);
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
            title.setTypeface(AndroidUtilities.bold());
            title.setGravity(Gravity.CENTER);
            card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            TextView sub = new TextView(context);
            sub.setText(subText);
            sub.setTextColor(pal.inkMuted);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            sub.setGravity(Gravity.CENTER);
            card.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView cancel = new TextView(context);
            cancel.setText("Отмена");
            cancel.setTextColor(pal.ink);
            cancel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            cancel.setTypeface(AndroidUtilities.bold());
            cancel.setGravity(Gravity.CENTER);
            cancel.setBackground(HerDesign.pill(pal.surfaceAlt));
            cancel.setOnClickListener(v -> dialog.dismiss());
            row.addView(cancel, LayoutHelper.createLinear(0, 42, 1f, 0, 0, 8, 0));

            TextView ok = new TextView(context);
            ok.setText(confirmText);
            ok.setTextColor(pal.onAccent);
            ok.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            ok.setTypeface(AndroidUtilities.bold());
            ok.setGravity(Gravity.CENTER);
            ok.setBackground(HerDesign.pill(pal.accent));
            ok.setOnClickListener(v -> {
                dialog.dismiss();
                proceed.run();
            });
            row.addView(ok, LayoutHelper.createLinear(0, 42, 1f));

            card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(296), ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.show();
        } catch (Throwable ignored) {
            proceed.run();
        }
    }
}
