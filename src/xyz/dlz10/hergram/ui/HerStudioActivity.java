/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerBrand;
import xyz.dlz10.hergram.HerCloudBadges;
import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerKittyVault;
import xyz.dlz10.hergram.HerUpdater;

/**
 * Root HerGram Studio settings hub.
 */
public class HerStudioActivity extends UniversalFragment {

    private static final int ID_APPEARANCE = 1;
    private static final int ID_CHATS = 2;
    private static final int ID_PROFILE_CLOUD = 3;
    private static final int ID_BADGES = 4;
    private static final int ID_REDEEM_BADGE = 5;
    private static final int ID_SUPPORTER = 6;
    private static final int ID_PRIVACY = 7;
    private static final int ID_KITTIES = 8;
    private static final int ID_UPDATES = 9;
    private static final int ID_CHANNEL = 10;
    private static final int ID_DEV = 11;

    private View headerCard;
    private View channelCard;

    @Override
    protected CharSequence getTitle() {
        return HerBrand.APP_NAME;
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getContext();
        if (ctx != null) {
            if (headerCard == null) headerCard = buildStudioHeader(ctx);
            items.add(UItem.asCustom(headerCard));
        }

        items.add(UItem.asHeader("Модули HerGram"));
        items.add(UItem.asButton(ID_APPEARANCE, R.drawable.hergram_ic_palette, "Оформление и иконки", "10 тем • 8 форм • Пузыри"));
        items.add(UItem.asButton(ID_CHATS, R.drawable.hergram_ic_chat_bubble, "Чаты и AyuGram 2.0", "Серые удалённые • Diff правок"));
        items.add(UItem.asButton(ID_PROFILE_CLOUD, R.drawable.hergram_ic_account_circle, "Облачный профиль", "Баннер и градиент в Firebase"));
        int badgesCount = HerCloudBadges.all().size();
        items.add(UItem.asButton(ID_BADGES, R.drawable.hergram_ic_badge, "Облачные значки",
                HerCloudBadges.CATALOG_LIST.size() + " стилей · " + (badgesCount == 0 ? "пусто" : badgesCount + " активных")));
        items.add(UItem.asButton(ID_REDEEM_BADGE, R.drawable.hergram_ic_redeem, "Активировать код значка", "Ввести код ABCD_123FHG456"));
        items.add(UItem.asButton(ID_SUPPORTER, R.drawable.hergram_ic_volunteer_activism, "Значок Саппортера (Донат)", "Поддержать проект и автора"));
        items.add(UItem.asButton(ID_PRIVACY, R.drawable.hergram_ic_shield_person, "Приватность и стриминг", "Маскировка номера и экрана"));
        items.add(UItem.asButton(ID_KITTIES, R.drawable.hergram_ic_pets, "Котики HerMax", "Пасхалка с талисманами"));
        items.add(UItem.asShadow(null));

        if (ctx != null) {
            if (channelCard == null) channelCard = buildChannelCard(ctx);
            items.add(UItem.asCustom(channelCard));
            items.add(UItem.asShadow(null));
        }

        items.add(UItem.asHeader("О клиенте"));
        items.add(UItem.asButton(ID_UPDATES, R.drawable.hergram_ic_info, "Версия и обновления", HerBrand.APP_VERSION));
        items.add(UItem.asButton(ID_CHANNEL, R.drawable.hergram_ic_campaign, "Официальный канал", HerBrand.CHANNEL_HANDLE));
        items.add(UItem.asButton(ID_DEV, R.drawable.hergram_ic_person, "Разработчик", HerBrand.AUTHOR_HANDLE));
        items.add(UItem.asShadow("HerGram " + HerBrand.APP_VERSION + " · @dlz10.xyz · Канал " + HerBrand.CHANNEL_HANDLE));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_APPEARANCE:
                presentFragment(new HerAppearanceActivity());
                break;
            case ID_CHATS:
                presentFragment(new HerChatToolsActivity());
                break;
            case ID_PROFILE_CLOUD:
                presentFragment(new HerProfileCloudActivity());
                break;
            case ID_BADGES:
                presentFragment(new HerBadgesActivity());
                break;
            case ID_REDEEM_BADGE:
                HerCloudBadges.openRedeemDialog(getContext(), currentAccount, null, () -> {
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                });
                break;
            case ID_SUPPORTER:
                HerCloudBadges.showSupporterDialog(getContext(), currentAccount, () -> {
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                });
                break;
            case ID_PRIVACY:
                presentFragment(new HerPrivacyActivity());
                break;
            case ID_KITTIES:
                HerKittyVault.openShowcase(getParentActivity(), 0);
                break;
            case ID_UPDATES:
                HerUpdater.checkNow(info -> {
                    if (info == null) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Не удалось проверить обновления в Firebase").show();
                    } else if (info.newer) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Доступна версия " + info.version + " в " + HerBrand.CHANNEL_HANDLE).show();
                        Browser.openUrl(getContext(), info.apkUrl);
                    } else {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "У вас актуальный HerGram " + HerBrand.APP_VERSION).show();
                    }
                });
                break;
            case ID_CHANNEL:
                Browser.openUrl(getContext(), HerBrand.CHANNEL_URL);
                break;
            case ID_DEV:
                Browser.openUrl(getContext(), HerBrand.AUTHOR_URL);
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private View buildStudioHeader(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        FrameLayout outer = new FrameLayout(ctx);
        outer.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(12), AndroidUtilities.dp(16), AndroidUtilities.dp(12));

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surfaceAlt, 24));
        card.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16));

        HerDesign.EmblemView emblem = new HerDesign.EmblemView(ctx, pal.accent, pal.onAccent, HerDesign.GLYPH_H);
        emblem.setOnClickListener(v -> emblem.spin(360f));
        emblem.setOnLongClickListener(v -> {
            HerKittyVault.openShowcase(getParentActivity(), 0);
            return true;
        });
        card.addView(emblem, LayoutHelper.createLinear(56, 56, 0, 0, 14, 0));
        emblem.spin(180f);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(ctx);
        title.setText(HerBrand.APP_NAME + " Studio");
        title.setTextColor(pal.ink);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
        title.setTypeface(AndroidUtilities.bold());
        col.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText("HerMax Violet • Версия " + HerBrand.APP_VERSION + " • " + HerBrand.AUTHOR_HANDLE);
        sub.setTextColor(pal.inkMuted);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        col.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 10));

        TextView pill = new TextView(ctx);
        pill.setText("Присоединиться к " + HerBrand.CHANNEL_HANDLE);
        pill.setTextColor(pal.onAccent);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        pill.setTypeface(AndroidUtilities.bold());
        pill.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(6), AndroidUtilities.dp(12), AndroidUtilities.dp(6));
        pill.setBackground(HerDesign.pill(pal.accent));
        pill.setOnClickListener(v -> Browser.openUrl(ctx, HerBrand.CHANNEL_URL));
        col.addView(pill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        card.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        outer.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return outer;
    }

    private View buildChannelCard(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        FrameLayout outer = new FrameLayout(ctx);
        outer.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(4), AndroidUtilities.dp(16), AndroidUtilities.dp(4));

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surfaceAlt, 22));
        card.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));

        TextView title = new TextView(ctx);
        title.setText("Канал " + HerBrand.CHANNEL_HANDLE);
        title.setTextColor(pal.ink);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        title.setTypeface(AndroidUtilities.bold());
        card.addView(title);

        TextView body = new TextView(ctx);
        body.setText("Новые сборки, коды на значки и новости от " + HerBrand.AUTHOR_HANDLE + ": " + HerBrand.CHANNEL_URL);
        body.setTextColor(pal.inkMuted);
        body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        card.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 12));

        TextView btn = new TextView(ctx);
        btn.setText("Вступить в канал");
        btn.setTextColor(pal.onAccent);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(HerDesign.pill(pal.accent));
        btn.setOnClickListener(v -> Browser.openUrl(ctx, HerBrand.CHANNEL_URL));
        card.addView(btn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 42));

        outer.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return outer;
    }
}
