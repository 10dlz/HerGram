/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.Context;
import android.widget.LinearLayout;

import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import xyz.dlz10.hergram.HerPrefs;
import xyz.dlz10.hergram.HerPrivacy;

/**
 * Streamer, Ghost Mode 2.0 & Screen Privacy settings in Material You 3 Expressive design.
 */
public class HerPrivacyActivity extends HerM3Views.BaseM3Fragment {

    @Override
    protected String getM3Title() {
        return "Приватность";
    }

    @Override
    protected String getM3Subtitle() {
        return "Призрак · Анонимные истории · Защита экрана";
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        boolean allGhost = HerPrefs.stealthRead() && HerPrefs.hideTyping() && HerPrefs.hideVoiceListenAck() && HerPrefs.ghostStories();

        // 0. One-tap Master Ghost Mode
        root.addView(HerM3Views.sectionLabel(ctx, "Быстрый режим"));
        LinearLayout masterCard = HerM3Views.card(ctx);
        masterCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_visibility_off,
                "Полный режим Призрака",
                "Включает разом нечиталку, скрытие набора, ГС и историй",
                allGhost, on -> {
                    HerPrefs.setStealthRead(on);
                    HerPrefs.setHideTyping(on);
                    HerPrefs.setHideVoiceListenAck(on);
                    HerPrefs.setGhostStories(on);
                    rebuildScreen();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info,
                            on ? "Режим Призрака полностью активирован" : "Режим Призрака отключён").show();
                }));
        root.addView(masterCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 1. Stealth
        root.addView(HerM3Views.sectionLabel(ctx, "Режим невидимки (Нечиталка)"));
        LinearLayout stealthCard = HerM3Views.card(ctx);
        stealthCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_visibility_off,
                "Не читать сообщения",
                "Собеседник не увидит две галочки при открытии чата",
                HerPrefs.stealthRead(),
                HerPrefs::setStealthRead));
        stealthCard.addView(HerM3Views.divider(ctx));
        stealthCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_looks,
                "Анонимный просмотр историй",
                "Не отправляет серверу отметку о просмотре чужих сторис",
                HerPrefs.ghostStories(),
                HerPrefs::setGhostStories));
        stealthCard.addView(HerM3Views.divider(ctx));
        stealthCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_keyboard,
                "Скрывать статус «печатает…»",
                "Блокирует отправку индикатора набора текста и записи",
                HerPrefs.hideTyping(),
                HerPrefs::setHideTyping));
        stealthCard.addView(HerM3Views.divider(ctx));
        stealthCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_visibility,
                "Скрывать прослушивание ГС и кружков",
                "Метка прослушивания не отправляется на сервер",
                HerPrefs.hideVoiceListenAck(),
                HerPrefs::setHideVoiceListenAck));
        stealthCard.addView(HerM3Views.divider(ctx));
        stealthCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_chat_bubble,
                "Подтверждать отправку стикеров",
                "Запрашивает подтверждение перед случайной отправкой",
                HerPrefs.confirmStickers(),
                HerPrefs::setConfirmStickers));
        root.addView(stealthCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(HerM3Views.footerHint(ctx, "Быстрый переключатель «Невидимка» также доступен в меню списка чатов."));

        // 2. Streamer
        root.addView(HerM3Views.sectionLabel(ctx, "Режим стримера"));
        LinearLayout streamerCard = HerM3Views.card(ctx);
        streamerCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_shield_person,
                "Скрывать номер телефона",
                "Маскирует ваш номер в настройках и меню",
                HerPrefs.streamerHidePhone(),
                HerPrefs::setStreamerHidePhone));
        streamerCard.addView(HerM3Views.divider(ctx));
        streamerCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_person,
                "Скрывать @username",
                "Заменяет ваш логин на звёздочки в профиле",
                HerPrefs.streamerHideUsername(),
                HerPrefs::setStreamerHideUsername));
        root.addView(streamerCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 3. Screen Security
        root.addView(HerM3Views.sectionLabel(ctx, "Защита экрана"));
        LinearLayout secCard = HerM3Views.card(ctx);
        secCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_blur_on,
                "Запретить скриншоты",
                "Включает системный FLAG_SECURE и скрывает превью в недавних",
                HerPrefs.blockScreenshots(), on -> {
                    HerPrefs.setBlockScreenshots(on);
                    HerPrivacy.syncWindowSecurity(getParentActivity());
                }));
        root.addView(secCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }
}
