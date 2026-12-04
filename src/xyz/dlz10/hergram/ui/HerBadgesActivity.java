/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.util.List;

import xyz.dlz10.hergram.HerBrand;
import xyz.dlz10.hergram.HerCloudBadges;
import xyz.dlz10.hergram.HerDesign;

/**
 * Cloud Badges Hub in Material You 3 Expressive design.
 */
public class HerBadgesActivity extends HerM3Views.BaseM3Fragment {

    @Override
    protected String getM3Title() {
        return "Облачные значки";
    }

    @Override
    protected String getM3Subtitle() {
        return HerCloudBadges.CATALOG_LIST.size() + " векторных стилей · Firebase";
    }

    @Override
    public boolean onFragmentCreate() {
        HerCloudBadges.syncNow(this::rebuildScreen);
        return super.onFragmentCreate();
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        HerDesign.Palette pal = HerDesign.palette();

        // Promo banner
        LinearLayout promo = new LinearLayout(ctx);
        promo.setOrientation(LinearLayout.HORIZONTAL);
        promo.setGravity(Gravity.CENTER_VERTICAL);
        promo.setBackground(HerDesign.squircle(pal.container, 26));
        promo.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16));

        HerDesign.EmblemView emblem = new HerDesign.EmblemView(
                ctx, pal.accent, pal.onAccent, HerDesign.GLYPH_HEART);
        emblem.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            emblem.spin(360f);
        });
        promo.addView(emblem, LayoutHelper.createLinear(50, 50, 0, 0, 14, 0));

        LinearLayout pCol = new LinearLayout(ctx);
        pCol.setOrientation(LinearLayout.VERTICAL);
        TextView pTitle = new TextView(ctx);
        pTitle.setText("Значки HerGram");
        pTitle.setTextColor(pal.onContainer);
        pTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16.5f);
        pTitle.setTypeface(AndroidUtilities.bold());
        pCol.addView(pTitle);

        TextView pSub = new TextView(ctx);
        pSub.setText("Работают у пользователей, групп и каналов. Активируй коды от " + HerBrand.AUTHOR_HANDLE + ".");
        pSub.setTextColor(pal.onContainer);
        pSub.setAlpha(0.8f);
        pSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        pCol.addView(pSub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 3, 0, 0));
        promo.addView(pCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        root.addView(promo, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 6));

        // Actions
        root.addView(HerM3Views.sectionLabel(ctx, "Получение и активация"));
        LinearLayout actCard = HerM3Views.card(ctx);
        actCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_redeem,
                "Активировать код значка",
                "Профиль, группа или канал",
                null,
                () -> HerCloudBadges.openRedeemDialog(getContext(), currentAccount, null, this::rebuildScreen)));
        actCard.addView(HerM3Views.divider(ctx));
        actCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_volunteer_activism,
                "Значок Саппортера",
                "Поддержать развитие HerGram",
                null,
                () -> HerCloudBadges.showSupporterDialog(getContext(), currentAccount, this::rebuildScreen)));
        actCard.addView(HerM3Views.divider(ctx));
        actCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_badge,
                "Галерея всех значков",
                "Просмотреть все векторные стили",
                String.valueOf(HerCloudBadges.CATALOG_LIST.size()),
                () -> HerCloudBadges.showAllCatalogDialog(getContext())));
        actCard.addView(HerM3Views.divider(ctx));
        actCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_restart_alt,
                "Обновить значки из Firebase",
                "Синхронизировать активные выдачи",
                null,
                () -> HerCloudBadges.syncNow(() -> {
                    rebuildScreen();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Значки синхронизированы").show();
                })));
        root.addView(actCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Active Badges
        List<HerCloudBadges.Badge> badges = HerCloudBadges.all();
        root.addView(HerM3Views.sectionLabel(ctx, "Активные в облаке (" + badges.size() + ")"));
        if (badges.isEmpty()) {
            root.addView(HerM3Views.footerHint(ctx,
                    "Список значков пока пуст. Значки выдаются " + HerBrand.AUTHOR_HANDLE + " или активируются кодом."));
        } else {
            LinearLayout listCard = HerM3Views.card(ctx);
            for (int i = 0; i < badges.size(); i++) {
                if (i > 0) listCard.addView(HerM3Views.divider(ctx));
                HerCloudBadges.Badge b = badges.get(i);
                listCard.addView(buildBadgeRow(ctx, b));
            }
            root.addView(listCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            root.addView(HerM3Views.footerHint(ctx, "Нажмите на любой значок для просмотра описания. Коды: " + HerBrand.CHANNEL_HANDLE));
        }
    }

    private View buildBadgeRow(Context ctx, HerCloudBadges.Badge b) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(11), AndroidUtilities.dp(4), AndroidUtilities.dp(11));

        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(HerCloudBadges.createDrawable(b, AndroidUtilities.dp(32)));
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        row.addView(iv, LayoutHelper.createLinear(38, 38, 0, 0, 14, 0));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText(b.displayTitle());
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        t.setTypeface(AndroidUtilities.bold());
        col.addView(t);

        String kind = b.peerId < 0 ? "Чат/Канал: " + b.peerId : "ID: " + b.peerId;
        TextView s = new TextView(ctx);
        s.setText(kind);
        s.setTextColor(pal.inkMuted);
        s.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        col.addView(s, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        row.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            HerM3Views.animateBounce(v);
            HerCloudBadges.showBadgeSheet(getContext(), b);
        });
        return row;
    }
}
