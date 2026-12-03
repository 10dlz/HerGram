/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.view.View;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerPrefs;
import xyz.dlz10.hergram.HerPrivacy;

/**
 * Streamer & Screen Privacy settings for HerGram.
 */
public class HerPrivacyActivity extends UniversalFragment {

    private static final int ID_HIDE_PHONE = 1;
    private static final int ID_HIDE_USER = 2;
    private static final int ID_SCREENSHOTS = 3;
    private static final int ID_STEALTH_READ = 4;
    private static final int ID_HIDE_TYPING = 5;
    private static final int ID_HIDE_VOICE_ACK = 6;
    private static final int ID_CONFIRM_STICKERS = 7;

    @Override
    protected CharSequence getTitle() {
        return "Приватность и стриминг";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Режим невидимки (Нечиталка)"));
        items.add(UItem.asButtonCheck(ID_STEALTH_READ, "Не читать сообщения (Невидимка)", "Собеседник не увидит две галочки при открытии чата")
                .setChecked(HerPrefs.stealthRead()));
        items.add(UItem.asButtonCheck(ID_HIDE_TYPING, "Скрывать статус «печатает…»", "Не отправляет индикатор набора текста и записи голосовых")
                .setChecked(HerPrefs.hideTyping()));
        items.add(UItem.asButtonCheck(ID_HIDE_VOICE_ACK, "Скрывать прослушивание ГС и кружков", "Метка прослушивания не уходит на сервер")
                .setChecked(HerPrefs.hideVoiceListenAck()));
        items.add(UItem.asButtonCheck(ID_CONFIRM_STICKERS, "Подтверждать отправку стикеров", "Запрашивает подтверждение перед отправкой")
                .setChecked(HerPrefs.confirmStickers()));
        items.add(UItem.asShadow("Быстрый переключатель «Невидимка» также доступен в меню списка чатов (три точки)."));

        items.add(UItem.asHeader("Режим стримера"));
        items.add(UItem.asButtonCheck(ID_HIDE_PHONE, "Скрывать номер телефона", "Маскирует ваш номер в настройках и меню")
                .setChecked(HerPrefs.streamerHidePhone()));
        items.add(UItem.asButtonCheck(ID_HIDE_USER, "Скрывать @username", "Заменяет ваш логин на звёздочки в профиле")
                .setChecked(HerPrefs.streamerHideUsername()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Защита экрана"));
        items.add(UItem.asButtonCheck(ID_SCREENSHOTS, "Запретить скриншоты", "Включает системный FLAG_SECURE для окна приложения")
                .setChecked(HerPrefs.blockScreenshots()));
        items.add(UItem.asShadow("При включении запрета скриншотов система также скрывает превью чатов в списке недавних приложений."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_STEALTH_READ:
                HerPrefs.setStealthRead(!HerPrefs.stealthRead());
                break;
            case ID_HIDE_TYPING:
                HerPrefs.setHideTyping(!HerPrefs.hideTyping());
                break;
            case ID_HIDE_VOICE_ACK:
                HerPrefs.setHideVoiceListenAck(!HerPrefs.hideVoiceListenAck());
                break;
            case ID_CONFIRM_STICKERS:
                HerPrefs.setConfirmStickers(!HerPrefs.confirmStickers());
                break;
            case ID_HIDE_PHONE:
                HerPrefs.setStreamerHidePhone(!HerPrefs.streamerHidePhone());
                break;
            case ID_HIDE_USER:
                HerPrefs.setStreamerHideUsername(!HerPrefs.streamerHideUsername());
                break;
            case ID_SCREENSHOTS:
                HerPrefs.setBlockScreenshots(!HerPrefs.blockScreenshots());
                HerPrivacy.syncWindowSecurity(getParentActivity());
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
