/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.Context;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import xyz.dlz10.hergram.HerAntiDelete;
import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerPrefs;

/**
 * Chat Toolkit & AyuGram 2.1 settings + HerGram v2.4 Super Features in clean Material You 3 Expressive design.
 */
public class HerChatToolsActivity extends HerM3Views.BaseM3Fragment {

    private static final int[] LINE_CHOICES = {4, 6, 10, 16, 0};
    private static final String[] LINE_LABELS = {"4", "6", "10", "16", "Авто"};

    @Override
    protected String getM3Title() {
        return "Чаты и фишки";
    }

    @Override
    protected String getM3Subtitle() {
        return "AyuGram · Анти-реклама · Комфорт";
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        HerDesign.Palette pal = HerDesign.palette();

        // 1. Exclusive v2.4 Super Features
        root.addView(HerM3Views.sectionLabel(ctx, "Эксклюзивные функции HerGram"));
        LinearLayout proCard = HerM3Views.card(ctx);

        TextView dtLabel = new TextView(ctx);
        dtLabel.setText("Двойное нажатие по сообщению");
        dtLabel.setTextColor(pal.inkMuted);
        dtLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        dtLabel.setTypeface(AndroidUtilities.bold());
        proCard.addView(dtLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 8, 4, 6));

        String[] dtActions = {"Реакция", "Ответ", "Копия"};
        proCard.addView(new HerM3Views.M3SegmentedBar(ctx, dtActions, HerPrefs.doubleTapAction(), HerPrefs::setDoubleTapAction),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        proCard.addView(HerM3Views.divider(ctx));
        proCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_shield_person,
                "Блокировка рекламы в каналах",
                "Полностью вырезает рекламные посты Sponsored Telegram",
                HerPrefs.noSponsoredAds(),
                HerPrefs::setNoSponsoredAds));
        proCard.addView(HerM3Views.divider(ctx));
        proCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_graphic_eq,
                "Защита ГС от датчика уха",
                "Голосовые не гасят экран и не переходят в разговорный динамик",
                HerPrefs.disableProximityPause(),
                HerPrefs::setDisableProximityPause));
        proCard.addView(HerM3Views.divider(ctx));
        proCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_image,
                "Фото в HD качестве (95%)",
                "Меньше сжатия при отправке фотографий в чаты",
                HerPrefs.hdPhotoQuality(),
                HerPrefs::setHdPhotoQuality));
        proCard.addView(HerM3Views.divider(ctx));
        proCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_send,
                "Беззвучная отправка по умолчанию",
                "Отправляет сообщения без звука уведомления у получателя",
                HerPrefs.silentSendDefault(),
                HerPrefs::setSilentSendDefault));
        root.addView(proCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 2. AyuGram 2.1
        root.addView(HerM3Views.sectionLabel(ctx, "AyuGram 2.1 — Удалённые и правки"));
        LinearLayout ayuCard = HerM3Views.card(ctx);
        ayuCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_visibility,
                "Антиудаление сообщений",
                "Сохранять удалённые сообщения (" + HerAntiDelete.count() + " шт.)",
                HerPrefs.antiDelete(),
                HerPrefs::setAntiDelete));
        ayuCard.addView(HerM3Views.divider(ctx));
        ayuCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_format_paint,
                "Серый стиль для удалённых",
                "Приглушённый цвет с пометкой «удалено»",
                HerPrefs.antiDeleteGrayStyle(), on -> {
                    HerPrefs.setAntiDeleteGrayStyle(on);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
                }));
        ayuCard.addView(HerM3Views.divider(ctx));
        ayuCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_campaign,
                "Уведомление при удалении",
                "Мгновенно показывает кто удалил сообщение",
                HerPrefs.toastOnDelete(),
                HerPrefs::setToastOnDelete));
        ayuCard.addView(HerM3Views.divider(ctx));
        ayuCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_history,
                "История правок + Diff",
                "Сохраняет прошлые версии и подсвечивает изменения",
                HerPrefs.editHistory(),
                HerPrefs::setEditHistory));
        ayuCard.addView(HerM3Views.divider(ctx));
        ayuCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_tune,
                "Плавная анимация изменений",
                "Мягкий морфинг пузыря при редактировании (420 мс)",
                HerPrefs.smoothEdits(),
                HerPrefs::setSmoothEdits));
        ayuCard.addView(HerM3Views.divider(ctx));
        ayuCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_info,
                "Счётчик правок в подписи",
                "Показывает (2) в строке времени, если есть история",
                HerPrefs.showEditCount(),
                HerPrefs::setShowEditCount));

        int archiveCount = HerAntiDelete.logCount();
        ayuCard.addView(HerM3Views.divider(ctx));
        ayuCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_chat_bubble,
                "Архив удалённых",
                archiveCount == 0 ? "Пусто · тексты появятся после удаления" : "Открыть список и скопировать сообщения",
                String.valueOf(archiveCount),
                () -> HerAntiDelete.showArchiveDialog(getContext())));

        if (HerAntiDelete.count() > 0 || archiveCount > 0) {
            ayuCard.addView(HerM3Views.divider(ctx));
            ayuCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_delete,
                    "Очистить архив удалённых",
                    "Сбросить сохранённые пометки из кеша",
                    HerAntiDelete.count() + " шт.",
                    () -> HerM3Views.showConfirmDialog(ctx,
                            "Очистить архив удалённых?",
                            "Все пометки [удалено] и сохранённые тексты в кеше будут удалены.",
                            "Очистить",
                            () -> {
                                HerAntiDelete.clearAll();
                                rebuildScreen();
                                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Архив удалённых очищен").show();
                            })));
        }
        root.addView(ayuCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 3. Comfort & Navigation
        root.addView(HerM3Views.sectionLabel(ctx, "Удобство и отображение"));
        LinearLayout comfortCard = HerM3Views.card(ctx);
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_visibility_off,
                "Скрыть истории сверху",
                "Убирает полосу сторис в списке чатов",
                HerPrefs.hideStories(), on -> {
                    HerPrefs.setHideStories(on);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated);
                }));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_campaign,
                "Отключить переход к следующему каналу",
                "Не переключает канал при свайпе вверх в конце ленты",
                HerPrefs.disableNextChannel(),
                HerPrefs::setDisableNextChannel));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_history,
                "Показывать секунды в сообщениях",
                "Точное время отправки (например 14:25:09)",
                HerPrefs.showSeconds(), on -> {
                    HerPrefs.setShowSeconds(on);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
                }));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_shield_person,
                "Подтверждение звонка",
                "Спрашивать перед началом аудио- или видеозвонка",
                HerPrefs.confirmCalls(),
                HerPrefs::setConfirmCalls));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_person,
                "Показывать ID в профиле",
                "Быстрое копирование ID людей, групп и каналов",
                HerPrefs.showPeerIdInProfile(),
                HerPrefs::setShowPeerIdInProfile));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_link,
                "Очистка ссылок (CleanLink)",
                "Удаляет utm_*, fbclid, igsh и si= при открытии",
                HerPrefs.cleanShareLinks(),
                HerPrefs::setCleanShareLinks));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_star,
                "Серии переписки (Streaks)",
                "Считает дни общения без задержки интерфейса",
                HerPrefs.streaksEnabled(),
                HerPrefs::setStreaksEnabled));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_tab,
                "Скрыть вкладку «Все чаты»",
                "Оставляет только пользовательские папки",
                HerPrefs.hideAllChatsTab(), on -> {
                    HerPrefs.setHideAllChatsTab(on);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogFiltersUpdated);
                }));
        comfortCard.addView(HerM3Views.divider(ctx));
        comfortCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_info,
                "Скрыть приветственный баннер канала",
                "Не показывать всплывающую плашку при запуске",
                HerPrefs.disableWelcomeBanner(),
                HerPrefs::setDisableWelcomeBanner));
        root.addView(comfortCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 4. Input Bar
        root.addView(HerM3Views.sectionLabel(ctx, "Поле ввода сообщений"));
        LinearLayout inputCard = HerM3Views.card(ctx);

        TextView linesLabel = new TextView(ctx);
        linesLabel.setText("Максимум видимых строк");
        linesLabel.setTextColor(pal.inkMuted);
        linesLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        linesLabel.setTypeface(AndroidUtilities.bold());
        inputCard.addView(linesLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 8, 4, 6));

        int curRaw = HerPrefs.inputMaxLinesRaw();
        int selIdx = 1;
        for (int i = 0; i < LINE_CHOICES.length; i++) {
            if (LINE_CHOICES[i] == curRaw) {
                selIdx = i;
                break;
            }
        }
        inputCard.addView(new HerM3Views.M3SegmentedBar(ctx, LINE_LABELS, selIdx, idx ->
                HerPrefs.setInputMaxLines(LINE_CHOICES[idx])
        ), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        inputCard.addView(HerM3Views.divider(ctx));
        inputCard.addView(new HerM3Views.M3SliderRow(ctx, "Размер шрифта ввода", 14, 22, Math.round(HerPrefs.inputTextSize()), " sp",
                HerPrefs::setInputTextSize));
        root.addView(inputCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }
}
