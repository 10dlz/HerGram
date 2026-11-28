/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.view.View;

import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerPrefs;

/**
 * Chat Toolkit: Anti-Delete, Edit History, Clean Share Links, Streaks, Music Tab & Input customization.
 */
public class HerChatToolsActivity extends UniversalFragment {

    private static final int ID_ANTI_DELETE = 1;
    private static final int ID_EDIT_HISTORY = 2;
    private static final int ID_CLEAN_LINKS = 3;
    private static final int ID_STREAKS = 4;
    private static final int ID_MUSIC_TAB = 5;
    private static final int ID_HIDE_ALL_CHATS = 6;
    private static final int ID_INPUT_LINES = 7;

    @Override
    protected CharSequence getTitle() {
        return "Чаты и защита";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Безопасность и приватность сообщений"));
        items.add(UItem.asButtonCheck(ID_ANTI_DELETE, "Антиудаление сообщений", "Сохранять удалённые сообщения с пометкой")
                .setChecked(HerPrefs.antiDelete()));
        items.add(UItem.asButtonCheck(ID_EDIT_HISTORY, "История правок", "Записывать предыдущие версии при редактировании")
                .setChecked(HerPrefs.editHistory()));
        items.add(UItem.asButtonCheck(ID_CLEAN_LINKS, "Очистка ссылок (CleanLink)", "Удалять utm_*, fbclid, igsh и si= при открытии")
                .setChecked(HerPrefs.cleanShareLinks()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Интерфейс чатов и серии"));
        items.add(UItem.asButtonCheck(ID_STREAKS, "Огоньки серий 🔥", "Показывать серию переписки и котика HerMax")
                .setChecked(HerPrefs.streaksEnabled()));
        items.add(UItem.asButtonCheck(ID_MUSIC_TAB, "Вкладка музыки", "Отображать вкладку аудио в списке чатов")
                .setChecked(HerPrefs.musicTab()));
        items.add(UItem.asButtonCheck(ID_HIDE_ALL_CHATS, "Скрыть вкладку «Все чаты»", "Пока доступны пользовательские папки")
                .setChecked(HerPrefs.hideAllChatsTab()));
        items.add(UItem.asButton(ID_INPUT_LINES, "Высота поля ввода (строк)", String.valueOf(HerPrefs.inputMaxLinesRaw())));
        items.add(UItem.asShadow("Нажмите на высоту поля ввода, чтобы переключать 4 / 6 / 10 / 16 строк."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_ANTI_DELETE:
                HerPrefs.setAntiDelete(!HerPrefs.antiDelete());
                break;
            case ID_EDIT_HISTORY:
                HerPrefs.setEditHistory(!HerPrefs.editHistory());
                break;
            case ID_CLEAN_LINKS:
                HerPrefs.setCleanShareLinks(!HerPrefs.cleanShareLinks());
                break;
            case ID_STREAKS:
                HerPrefs.setStreaksEnabled(!HerPrefs.streaksEnabled());
                break;
            case ID_MUSIC_TAB:
                HerPrefs.setMusicTab(!HerPrefs.musicTab());
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_HIDE_ALL_CHATS:
                HerPrefs.setHideAllChatsTab(!HerPrefs.hideAllChatsTab());
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_INPUT_LINES: {
                int[] choices = {4, 6, 10, 16};
                int cur = HerPrefs.inputMaxLinesRaw();
                int next = choices[0];
                for (int i = 0; i < choices.length; i++) {
                    if (choices[i] == cur) {
                        next = choices[(i + 1) % choices.length];
                        break;
                    }
                }
                HerPrefs.setInputMaxLines(next);
                break;
            }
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
