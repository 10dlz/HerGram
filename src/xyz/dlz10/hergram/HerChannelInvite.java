/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.LayoutHelper;

/**
 * HerMax onboarding capsule and @HerDlz10 channel invitation sheet.
 */
public final class HerChannelInvite {

    private static boolean shownThisSession;

    private HerChannelInvite() {
    }

    public static void onChatListResumed(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (!HerPrefs.channelInviteShown()) {
            HerPrefs.setChannelInviteShown(true);
            shownThisSession = true;
            AndroidUtilities.runOnUIThread(() -> {
                if (!activity.isFinishing()) {
                    showWelcomeCapsule(activity);
                    showInviteDialog(activity);
                }
            }, 600);
            return;
        }
        if (!shownThisSession) {
            shownThisSession = true;
            AndroidUtilities.runOnUIThread(() -> {
                if (!activity.isFinishing()) {
                    showWelcomeCapsule(activity);
                }
            }, 450);
        }
    }

    public static void showWelcomeCapsule(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            HerDesign.Palette pal = HerDesign.palette();

            LinearLayout capsule = new LinearLayout(activity);
            capsule.setOrientation(LinearLayout.HORIZONTAL);
            capsule.setGravity(Gravity.CENTER_VERTICAL);
            capsule.setBackground(HerDesign.pill(pal.surfaceAlt));
            capsule.setElevation(AndroidUtilities.dp(8));
            capsule.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(16), AndroidUtilities.dp(8));

            ImageView crest = new ImageView(activity);
            crest.setImageDrawable(new HerDesign.ScallopCrestDrawable(pal.accent, pal.onAccent, HerDesign.GLYPH_H));
            capsule.addView(crest, LayoutHelper.createLinear(28, 28, 0, 0, 10, 0));

            TextView title = new TextView(activity);
            title.setText(isRu() ? "Добро пожаловать в HerGram" : "Welcome to HerGram");
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            title.setTypeface(AndroidUtilities.bold());
            title.setSingleLine(true);
            capsule.addView(title, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            lp.topMargin = AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12);
            capsule.setLayoutParams(lp);
            capsule.setAlpha(0f);
            capsule.setTranslationY(-AndroidUtilities.dp(34));

            decor.addView(capsule);
            capsule.setOnClickListener(v -> Browser.openUrl(activity, HerBrand.CHANNEL_URL));

            crest.animate().rotationBy(360f).setDuration(850).setInterpolator(new OvershootInterpolator(1.1f)).start();
            capsule.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(420)
                    .setInterpolator(new OvershootInterpolator(1.15f))
                    .start();

            AndroidUtilities.runOnUIThread(() -> {
                if (capsule.getParent() == decor) {
                    capsule.animate()
                            .alpha(0f)
                            .translationY(-AndroidUtilities.dp(24))
                            .setDuration(280)
                            .setListener(new AnimatorListenerAdapter() {
                                @Override
                                public void onAnimationEnd(Animator animation) {
                                    if (capsule.getParent() == decor) {
                                        decor.removeView(capsule);
                                    }
                                }
                            })
                            .start();
                }
            }, 3400);
        } catch (Throwable ignored) {
        }
    }

    public static void showInviteDialog(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            HerDesign.Palette pal = HerDesign.palette();
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setBackground(HerDesign.squircle(pal.surface, 26));
            card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(18));

            HerDesign.EmblemView emblem = new HerDesign.EmblemView(activity, pal.accent, pal.onAccent, HerDesign.GLYPH_H);
            card.addView(emblem, LayoutHelper.createLinear(68, 68, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 14));
            emblem.spin(360f);

            TextView title = new TextView(activity);
            title.setText(isRu() ? "Канал HerGram — @HerDlz10" : "Join HerGram — @HerDlz10");
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
            title.setTypeface(AndroidUtilities.bold());
            title.setGravity(Gravity.CENTER);
            card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

            TextView body = new TextView(activity);
            body.setText(isRu()
                    ? "Вступите в официальный канал https://t.me/HerDlz10 — там выходят обновления, значки из облака Firebase и новости.\n\nРазработчик: @dlz10"
                    : "Join the official channel https://t.me/HerDlz10 for updates, Firebase cloud badges, and announcements.\n\nDeveloper: @dlz10");
            body.setTextColor(pal.inkMuted);
            body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            body.setGravity(Gravity.CENTER);
            body.setLineSpacing(AndroidUtilities.dp(3), 1f);
            card.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 18));

            TextView join = new TextView(activity);
            join.setText(isRu() ? "Вступить в @HerDlz10" : "Open @HerDlz10");
            join.setTextColor(pal.onAccent);
            join.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            join.setTypeface(AndroidUtilities.bold());
            join.setGravity(Gravity.CENTER);
            join.setBackground(HerDesign.pill(pal.accent));
            join.setOnClickListener(v -> {
                dialog.dismiss();
                Browser.openUrl(activity, HerBrand.CHANNEL_URL);
            });
            card.addView(join, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 46, 0, 0, 0, 8));

            TextView later = new TextView(activity);
            later.setText(isRu() ? "Позже" : "Later");
            later.setTextColor(pal.inkMuted);
            later.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            later.setTypeface(AndroidUtilities.bold());
            later.setGravity(Gravity.CENTER);
            later.setPadding(0, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(4));
            later.setOnClickListener(v -> dialog.dismiss());
            card.addView(later, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(312), ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    private static boolean isRu() {
        try {
            String lang = LocaleController.getInstance().getCurrentLocale().getLanguage();
            return "ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang);
        } catch (Throwable ignored) {
            return true;
        }
    }
}
