/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.app.AlertDialog;
import android.view.View;

import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerAntiDelete;
import xyz.dlz10.hergram.HerPrefs;

/**
 * Chat Toolkit & AyuGram 2.0 Settings: Anti-Delete with gray styling, smooth edits & diff history,
 * call confirmation, peer ID row, CleanLink, Streaks, Music Tab & Input customization.
 */
public class HerChatToolsActivity extends UniversalFragment {

    private static final int ID_ANTI_DELETE = 1;
    private static final int ID_ANTI_DELETE_GRAY = 2;
    private static final int ID_EDIT_HISTORY = 3;
    private static final int ID_SMOOTH_EDITS = 4;
    private static final int ID_SHOW_EDIT_COUNT = 5;
    private static final int ID_CLEAR_DELETED = 6;
    private static final int ID_CLEAN_LINKS = 7;
    private static final int ID_CONFIRM_CALLS = 8;
    private static final int ID_SHOW_PEER_ID = 9;
    private static final int ID_STREAKS = 10;
    private static final int ID_MUSIC_TAB = 11;
    private static final int ID_HIDE_ALL_CHATS = 12;
    private static final int ID_INPUT_LINES = 13;
    private static final int ID_INPUT_SP = 14;

    private static final int ID_VIEW_DELETED_ARCHIVE = 15;

    @Override
    protected CharSequence getTitle() {
        return "Чаты и AyuGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("AyuGram 2.1 — Удалённые и правки"));
        items.add(UItem.asButtonCheck(ID_ANTI_DELETE, "Антиудаление сообщений", "Сохранять удалённые сообщения в чатах (" + HerAntiDelete.count() + " шт.)")
                .setChecked(HerPrefs.antiDelete()));
        items.add(UItem.asButtonCheck(ID_ANTI_DELETE_GRAY, "Серый стиль для удалённых", "Делает удалённые сообщения приглушённо-серыми с пометкой «удалено»")
                .setChecked(HerPrefs.antiDeleteGrayStyle()));
        items.add(UItem.asButtonCheck(ID_EDIT_HISTORY, "История правок + Diff", "Записывает предыдущие версии и подсвечивает изменённые слова")
                .setChecked(HerPrefs.editHistory()));
        items.add(UItem.asButtonCheck(ID_SMOOTH_EDITS, "Плавная анимация изменений", "Удлиняет морфинг и кроссфейд пузыря при редактировании (420 мс)")
                .setChecked(HerPrefs.smoothEdits()));
        items.add(UItem.asButtonCheck(ID_SHOW_EDIT_COUNT, "Счётчик правок в подписи", "Показывает (2) в строке времени, если есть история")
                .setChecked(HerPrefs.showEditCount()));
        int archiveCount = HerAntiDelete.logCount();
        items.add(UItem.asButton(ID_VIEW_DELETED_ARCHIVE, R.drawable.hergram_ic_visibility,
                "Архив удалённых (" + archiveCount + ")",
                archiveCount == 0 ? "Пусто · тексты появятся после удаления" : "Нажмите, чтобы просмотреть и скопировать"));
        if (HerAntiDelete.count() > 0 || archiveCount > 0) {
            items.add(UItem.asButton(ID_CLEAR_DELETED, R.drawable.hergram_ic_delete, "Очистить архив удалённых", HerAntiDelete.count() + " записей"));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Удобство и защита"));
        items.add(UItem.asButtonCheck(ID_CONFIRM_CALLS, "Подтверждение звонка", "Спрашивать перед началом аудио- или видеозвонка")
                .setChecked(HerPrefs.confirmCalls()));
        items.add(UItem.asButtonCheck(ID_SHOW_PEER_ID, "Показывать ID в профиле", "Удобно для просмотра и копирования ID людей, групп и каналов")
                .setChecked(HerPrefs.showPeerIdInProfile()));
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
        String linesVal = HerPrefs.inputMaxLinesRaw() <= 0 ? "Без лимита" : String.valueOf(HerPrefs.inputMaxLinesRaw());
        items.add(UItem.asButton(ID_INPUT_LINES, R.drawable.hergram_ic_keyboard, "Высота поля ввода (строк)", linesVal));
        items.add(UItem.asButton(ID_INPUT_SP, R.drawable.hergram_ic_font_download, "Размер текста поля ввода", (int) HerPrefs.inputTextSize() + " sp"));
        items.add(UItem.asShadow("Нажмите на высоту (4 / 6 / 10 / 16 / Без лимита) или размер шрифта ввода (15 / 17 / 18 / 20 sp)."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_ANTI_DELETE:
                HerPrefs.setAntiDelete(!HerPrefs.antiDelete());
                break;
            case ID_ANTI_DELETE_GRAY:
                HerPrefs.setAntiDeleteGrayStyle(!HerPrefs.antiDeleteGrayStyle());
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_EDIT_HISTORY:
                HerPrefs.setEditHistory(!HerPrefs.editHistory());
                break;
            case ID_SMOOTH_EDITS:
                HerPrefs.setSmoothEdits(!HerPrefs.smoothEdits());
                break;
            case ID_SHOW_EDIT_COUNT:
                HerPrefs.setShowEditCount(!HerPrefs.showEditCount());
                break;
            case ID_VIEW_DELETED_ARCHIVE:
                HerAntiDelete.showArchiveDialog(getContext());
                return;
            case ID_CLEAR_DELETED:
                if (getContext() != null) {
                    new AlertDialog.Builder(getContext())
                            .setTitle("Очистить архив удалённых?")
                            .setMessage("Пометки [удалено] в кеше приложения будут сброшены.")
                            .setPositiveButton("Очистить", (d, w) -> {
                                HerAntiDelete.clearAll();
                                listView.adapter.update(true);
                                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Архив удалённых очищен").show();
                            })
                            .setNegativeButton("Отмена", null)
                            .show();
                }
                return;
            case ID_CLEAN_LINKS:
                HerPrefs.setCleanShareLinks(!HerPrefs.cleanShareLinks());
                break;
            case ID_CONFIRM_CALLS:
                HerPrefs.setConfirmCalls(!HerPrefs.confirmCalls());
                break;
            case ID_SHOW_PEER_ID:
                HerPrefs.setShowPeerIdInProfile(!HerPrefs.showPeerIdInProfile());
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
                int[] choices = {4, 6, 10, 16, 0};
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
            case ID_INPUT_SP: {
                float[] sizes = {15f, 17f, 18f, 20f};
                float cur = HerPrefs.inputTextSize();
                float next = sizes[0];
                for (int i = 0; i < sizes.length; i++) {
                    if (Math.abs(sizes[i] - cur) < 0.5f) {
                        next = sizes[(i + 1) % sizes.length];
                        break;
                    }
                }
                HerPrefs.setInputTextSize(next);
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
