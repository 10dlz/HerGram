/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

import xyz.dlz10.hergram.HerBrand;
import xyz.dlz10.hergram.HerCloudBadges;
import xyz.dlz10.hergram.HerDesign;

/**
 * Cloud Badges Hub: redeem activation codes/links, inspect Supporter program,
 * browse all 28 badge styles, and view synced grants.
 */
public class HerBadgesActivity extends UniversalFragment {

    private static final int ID_REDEEM = 1;
    private static final int ID_SUPPORTER = 2;
    private static final int ID_CATALOG = 3;
    private static final int ID_SYNC = 4;
    private static final int ID_BADGE_BASE = 100;

    private View promoCard;

    @Override
    protected CharSequence getTitle() {
        return "Облачные значки";
    }

    @Override
    public boolean onFragmentCreate() {
        HerCloudBadges.syncNow(() -> {
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        return super.onFragmentCreate();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getContext();
        if (ctx != null) {
            if (promoCard == null) promoCard = buildPromoCard(ctx);
            items.add(UItem.asCustom(promoCard));
        }

        items.add(UItem.asHeader("Получение и активация"));
        items.add(UItem.asButton(ID_REDEEM, R.drawable.hergram_ic_redeem, "Активировать код значка", "Профиль, группа или канал"));
        items.add(UItem.asButton(ID_SUPPORTER, R.drawable.hergram_ic_volunteer_activism, "Значок Саппортера (Донат)", "Поддержать развитие HerGram"));
        items.add(UItem.asButton(ID_CATALOG, R.drawable.hergram_ic_badge, "Галерея всех значков", HerCloudBadges.CATALOG_LIST.size() + " векторных стилей"));
        items.add(UItem.asButton(ID_SYNC, R.drawable.hergram_ic_restart_alt, "Обновить значки из Firebase"));
        items.add(UItem.asShadow(null));

        List<HerCloudBadges.Badge> badges = HerCloudBadges.all();
        items.add(UItem.asHeader("Активные в облаке (" + badges.size() + ")"));
        if (badges.isEmpty()) {
            items.add(UItem.asShadow("Список значков в облаке пока пуст. Значки выдаются разработчиком "
                    + HerBrand.AUTHOR_HANDLE + " или активируются кодом и синхронизируются автоматически."));
        } else {
            for (int i = 0; i < badges.size(); i++) {
                HerCloudBadges.Badge b = badges.get(i);
                String kind = b.peerId < 0 ? "Чат/Канал: " + b.peerId : "ID: " + b.peerId;
                items.add(UItem.asButton(ID_BADGE_BASE + i,
                        HerCloudBadges.createDrawable(b, AndroidUtilities.dp(24)),
                        b.displayTitle() + " (" + kind + ")"));
            }
            items.add(UItem.asShadow("Нажмите на любой значок для просмотра описания. Выдача и коды: " + HerBrand.CHANNEL_HANDLE));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_REDEEM) {
            HerCloudBadges.openRedeemDialog(getContext(), currentAccount, null, () -> {
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            });
            return;
        }
        if (item.id == ID_SUPPORTER) {
            HerCloudBadges.showSupporterDialog(getContext(), currentAccount, () -> {
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            });
            return;
        }
        if (item.id == ID_CATALOG) {
            HerCloudBadges.showAllCatalogDialog(getContext());
            return;
        }
        if (item.id == ID_SYNC) {
            HerCloudBadges.syncNow(() -> {
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Значки синхронизированы").show();
            });
            return;
        }
        int idx = item.id - ID_BADGE_BASE;
        List<HerCloudBadges.Badge> badges = HerCloudBadges.all();
        if (idx >= 0 && idx < badges.size()) {
            HerCloudBadges.showBadgeSheet(getContext(), badges.get(idx));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private View buildPromoCard(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        FrameLayout outer = new FrameLayout(ctx);
        outer.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(12), AndroidUtilities.dp(16), AndroidUtilities.dp(8));

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surfaceAlt, 22));
        card.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));

        HerDesign.EmblemView emblem = new HerDesign.EmblemView(
                ctx, 0xFFEC4899, 0xFF8B5CF6, Color.WHITE, HerDesign.GLYPH_HEART, HerDesign.CREST_SCALLOP);
        emblem.setOnClickListener(v -> emblem.spin(360f));
        card.addView(emblem, LayoutHelper.createLinear(50, 50, 0, 0, 14, 0));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(ctx);
        t.setText("Облачные значки HerGram");
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        t.setTypeface(AndroidUtilities.bold());
        col.addView(t);

        TextView s = new TextView(ctx);
        s.setText("Работают у пользователей, групп и каналов. Активируй коды от " + HerBrand.AUTHOR_HANDLE + " и получай значок Саппортера.");
        s.setTextColor(pal.inkMuted);
        s.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        col.addView(s, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 3, 0, 0));

        card.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        outer.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return outer;
    }
}
