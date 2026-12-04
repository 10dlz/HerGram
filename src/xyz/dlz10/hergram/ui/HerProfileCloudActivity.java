/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerProfileCloud;

/**
 * Firebase RTDB Cloud Profile Studio in Material You 3 Expressive design.
 */
public class HerProfileCloudActivity extends HerM3Views.BaseM3Fragment {

    private static final int REQ_PICK_BANNER = 7711;

    private static final Object[][] GRADIENTS = {
            {"HerMax Violet", 0xFFD0BCFF, 0xFF8E6FE6},
            {"Неоновый закат", 0xFFFF8AC6, 0xFFD0BCFF},
            {"Лаванда и океан", 0xFF9CD4FF, 0xFFB8A3FF},
            {"Кристалл изумруд", 0xFF8EF0CE, 0xFF7BB8FF},
            {"Янтарный рассвет", 0xFFFFD08A, 0xFFE86A58},
            {"Убрать градиент имени", 0, 0}
    };

    private HerProfileCloud.UserRecord myRecord;

    @Override
    protected String getM3Title() {
        return "Облачный профиль";
    }

    @Override
    protected String getM3Subtitle() {
        return "Баннер и градиент имени · Firebase";
    }

    @Override
    public boolean onFragmentCreate() {
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        HerProfileCloud.fetchUser(uid, rec -> {
            myRecord = rec;
            rebuildScreen();
        });
        return super.onFragmentCreate();
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        // 1. Banner
        root.addView(HerM3Views.sectionLabel(ctx, "Шапка профиля в Firebase"));
        LinearLayout bannerCard = HerM3Views.card(ctx);
        boolean hasBanner = myRecord != null && myRecord.banner != null;
        bannerCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_wallpaper,
                hasBanner ? "Сменить баннер профиля" : "Загрузить баннер профиля",
                "Виден всем пользователям HerGram",
                hasBanner ? "Активен" : null,
                () -> {
                    Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                    pick.setType("image/*");
                    startActivityForResult(Intent.createChooser(pick, "Выберите баннер"), REQ_PICK_BANNER);
                }));
        if (hasBanner) {
            bannerCard.addView(HerM3Views.divider(ctx));
            bannerCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_delete,
                    "Удалить баннер",
                    "Вернуть стандартную шапку профиля",
                    null,
                    () -> HerProfileCloud.clearBanner(ok -> {
                        if (ok) {
                            myRecord = null;
                            rebuildScreen();
                            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Баннер удалён").show();
                        } else {
                            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Ошибка Firebase").show();
                        }
                    })));
        }
        root.addView(bannerCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 2. Gradient Name Swatches
        root.addView(HerM3Views.sectionLabel(ctx, "Градиент имени"));
        LinearLayout gradCard = HerM3Views.card(ctx);
        HerDesign.Palette pal = HerDesign.palette();

        for (int i = 0; i < GRADIENTS.length; i++) {
            if (i > 0) gradCard.addView(HerM3Views.divider(ctx));
            final String title = (String) GRADIENTS[i][0];
            final int c1 = (Integer) GRADIENTS[i][1];
            final int c2 = (Integer) GRADIENTS[i][2];

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(12), AndroidUtilities.dp(4), AndroidUtilities.dp(12));

            View swatch = new View(ctx);
            if (c1 != 0 && c2 != 0) {
                GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{c1, c2});
                gd.setCornerRadius(AndroidUtilities.dp(12));
                swatch.setBackground(gd);
            } else {
                swatch.setBackground(HerDesign.squircle(pal.surfaceAlt, 12));
            }
            row.addView(swatch, LayoutHelper.createLinear(44, 28, 0, 0, 14, 0));

            TextView tv = new TextView(ctx);
            tv.setText(title);
            tv.setTextColor(pal.ink);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            tv.setTypeface(AndroidUtilities.bold());
            row.addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                HerM3Views.animateBounce(v);
                HerProfileCloud.saveGradient(c1, c2, ok -> BulletinFactory.of(this)
                        .createSimpleBulletin(R.raw.info, ok ? "Градиент сохранён в облако" : "Не удалось сохранить в Firebase")
                        .show());
            });
            gradCard.addView(row);
        }
        root.addView(gradCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(HerM3Views.footerHint(ctx, "Данные синхронизируются напрямую через Firebase RTDB."));
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_PICK_BANNER && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Загружаю баннер в Firebase...").show();
                HerProfileCloud.saveBanner(uri, ok -> {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, ok ? "Баннер сохранён" : "Ошибка загрузки баннера").show();
                    if (ok) {
                        HerProfileCloud.fetchUser(UserConfig.getInstance(currentAccount).getClientUserId(), rec -> {
                            myRecord = rec;
                            rebuildScreen();
                        });
                    }
                });
            }
        }
        super.onActivityResultFragment(requestCode, resultCode, data);
    }
}
