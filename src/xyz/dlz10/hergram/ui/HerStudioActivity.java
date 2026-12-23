/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import xyz.dlz10.hergram.HerBrand;
import xyz.dlz10.hergram.HerCloudBadges;
import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerFocusTracker;
import xyz.dlz10.hergram.HerKittyVault;
import xyz.dlz10.hergram.HerPlugins;
import xyz.dlz10.hergram.HerPrefs;
import xyz.dlz10.hergram.HerTheme;
import xyz.dlz10.hergram.HerUpdater;

/**
 * Root HerGram Studio settings hub in authentic Material You 3 Expressive design.
 */
public class HerStudioActivity extends HerM3Views.BaseM3Fragment {

    private int lastThemeSig = Integer.MIN_VALUE;

    @Override
    protected String getM3Title() {
        return HerBrand.APP_NAME + " Studio";
    }

    @Override
    protected String getM3Subtitle() {
        return "Material You 3 · v" + HerBrand.APP_VERSION + " · " + HerUpdater.detectDeviceArch().toUpperCase();
    }

    @Override
    public void onResume() {
        super.onResume();
        int sig = computeThemeSig();
        if (lastThemeSig != Integer.MIN_VALUE && lastThemeSig != sig) {
            rebuildScreen();
        }
    }

    private int computeThemeSig() {
        return HerPrefs.themeSeed() * 31
                ^ (HerPrefs.themeSurfaceMode() << 3)
                ^ (HerPrefs.themeContrast() << 6)
                ^ (HerPrefs.violetTheme() ? 1 : 0)
                ^ (HerCloudBadges.all().size() << 9)
                ^ (HerPlugins.enabledCount() << 13);
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        lastThemeSig = computeThemeSig();

        // Expressive Hero Card + Live Stat Strip
        root.addView(buildHeroCard(ctx), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 6));
        root.addView(buildStatsRow(ctx), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 6));

        // Core Modules
        root.addView(HerM3Views.sectionLabel(ctx, "Персонализация, плагины и чаты"));
        LinearLayout mainCard = HerM3Views.card(ctx);
        mainCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_extension,
                "Плагины и макросы",
                "Свои команды, Unicode-шрифты, калькулятор, AdBlock, шифры",
                HerPlugins.enabledCount() + " / " + HerPlugins.all().size(),
                () -> presentFragment(new HerPluginsActivity())));
        mainCard.addView(HerM3Views.divider(ctx));
        mainCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_palette,
                "Редактор темы и панели",
                "Material You 3 · Все цвета · 12 аватарок · iOS 26 Glass",
                String.format("#%06X", (HerTheme.activeSeed() & 0xFFFFFF)),
                () -> presentFragment(new HerAppearanceActivity())));
        mainCard.addView(HerM3Views.divider(ctx));
        mainCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_chat_bubble,
                "Чаты и AyuGram 2.1",
                "Антиудаление · Анти-реклама · Двойной тап · HD Фото",
                null,
                () -> presentFragment(new HerChatToolsActivity())));
        mainCard.addView(HerM3Views.divider(ctx));
        mainCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_shield_person,
                "Приватность и стриминг",
                "Призрак · Анонимные истории · Скрытие номера · FLAG_SECURE",
                null,
                () -> presentFragment(new HerPrivacyActivity())));
        root.addView(mainCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Cloud & Identity
        root.addView(HerM3Views.sectionLabel(ctx, "Профиль и облако"));
        LinearLayout cloudCard = HerM3Views.card(ctx);
        cloudCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_account_circle,
                "Облачный профиль",
                "Баннер шапки и градиент имени в Firebase",
                null,
                () -> presentFragment(new HerProfileCloudActivity())));
        cloudCard.addView(HerM3Views.divider(ctx));
        int activeBadges = HerCloudBadges.all().size();
        cloudCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_badge,
                "Облачные значки",
                HerCloudBadges.CATALOG_LIST.size() + " векторных стилей",
                activeBadges > 0 ? String.valueOf(activeBadges) : null,
                () -> presentFragment(new HerBadgesActivity())));
        cloudCard.addView(HerM3Views.divider(ctx));
        cloudCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_redeem,
                "Активировать код значка",
                "Ввести код доступа для профиля, группы или канала",
                null,
                () -> HerCloudBadges.openRedeemDialog(getContext(), currentAccount, null, this::rebuildScreen)));
        cloudCard.addView(HerM3Views.divider(ctx));
        cloudCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_volunteer_activism,
                "Значок Саппортера",
                "Поддержать проект и получить особый значок",
                null,
                () -> HerCloudBadges.showSupporterDialog(getContext(), currentAccount, this::rebuildScreen)));
        cloudCard.addView(HerM3Views.divider(ctx));
        cloudCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_pets,
                "Котики HerMax",
                "Коллекция талисманов клиента",
                null,
                () -> HerKittyVault.openShowcase(getParentActivity(), 0)));
        root.addView(cloudCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Full Config Backup & Export
        root.addView(HerM3Views.sectionLabel(ctx, "Резервная копия"));
        LinearLayout backupCard = HerM3Views.card(ctx);
        backupCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_link,
                "Экспорт всего профиля (HERBACKUP)",
                "Тема, все фичи и ваши плагины в одной строке",
                "Копия",
                () -> {
                    String data = HerTheme.exportFullBackup();
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("HerGram Backup", data));
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Полный бэкап скопирован").show();
                }));
        backupCard.addView(HerM3Views.divider(ctx));
        backupCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_tune,
                "Восстановить профиль из строки",
                "Вставить код HERBACKUP:... с другого устройства",
                "Вставить",
                () -> HerM3Views.showInputDialog(ctx,
                        "Восстановление HerGram",
                        "Вставьте код HERBACKUP:...",
                        "",
                        "HERBACKUP:...",
                        "Применить",
                        raw -> {
                            if (HerTheme.importFullBackup(raw)) {
                                HerTheme.applySurfaceModeAndRefresh(this);
                                rebuildScreen();
                                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Конфигурация восстановлена").show();
                            } else {
                                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Некорректный код бэкапа").show();
                            }
                        })));
        root.addView(backupCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // About & Updates
        root.addView(HerM3Views.sectionLabel(ctx, "О клиенте"));
        LinearLayout aboutCard = HerM3Views.card(ctx);
        aboutCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_info,
                "Проверить обновления",
                "Автовыбор сборки: 64-bit, 32-bit или Universal",
                "v" + HerBrand.APP_VERSION,
                () -> HerUpdater.checkNow(info -> {
                    if (info == null) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Не удалось проверить обновления").show();
                    } else if (info.newer || !info.changelog.isEmpty()) {
                        HerUpdater.showUpdateDialog(getContext(), info);
                    } else {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Установлен актуальный HerGram " + HerBrand.APP_VERSION).show();
                    }
                })));
        aboutCard.addView(HerM3Views.divider(ctx));
        aboutCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_campaign,
                "Официальный канал",
                "Релизы, коды на значки и плагины",
                HerBrand.CHANNEL_HANDLE,
                () -> Browser.openUrl(getContext(), HerBrand.CHANNEL_URL)));
        aboutCard.addView(HerM3Views.divider(ctx));
        aboutCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_person,
                "Разработчик",
                "Автор и поддержка проекта",
                HerBrand.AUTHOR_HANDLE,
                () -> Browser.openUrl(getContext(), HerBrand.AUTHOR_URL)));
        root.addView(aboutCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(HerM3Views.footerHint(ctx, "HerGram " + HerBrand.APP_VERSION + " · " + HerBrand.AUTHOR_HANDLE + " · " + HerBrand.CHANNEL_HANDLE));
    }

    private View buildStatsRow(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);

        row.addView(statTile(ctx, pal, String.valueOf(HerFocusTracker.getMinutesToday()) + " м", "Фокус"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));
        row.addView(statTile(ctx, pal, String.valueOf(HerFocusTracker.getSentToday()), "Отправлено"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));
        row.addView(statTile(ctx, pal, String.valueOf(HerFocusTracker.getPluginsTotal()), "Плагины"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));
        row.addView(statTile(ctx, pal, String.valueOf(HerFocusTracker.getDeletedTotal()), "Спасено"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        return row;
    }

    private View statTile(Context ctx, HerDesign.Palette pal, String val, String label) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(HerDesign.squircle(pal.surface, 20));
        box.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(10), AndroidUtilities.dp(6), AndroidUtilities.dp(10));

        TextView v = new TextView(ctx);
        v.setText(val);
        v.setTextColor(pal.textAccent);
        v.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f);
        v.setTypeface(AndroidUtilities.bold());
        box.addView(v);

        TextView l = new TextView(ctx);
        l.setText(label);
        l.setTextColor(pal.inkMuted);
        l.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
        box.addView(l);
        return box;
    }

    private View buildHeroCard(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(HerDesign.squircle(pal.container, 28));
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18));

        HerDesign.EmblemView emblem = new HerDesign.EmblemView(ctx, pal.accent, pal.onAccent, HerDesign.GLYPH_PLANE);
        emblem.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            emblem.spin(360f);
        });
        emblem.setOnLongClickListener(v -> {
            HerKittyVault.openShowcase(getParentActivity(), 0);
            return true;
        });
        card.addView(emblem, LayoutHelper.createLinear(58, 58, 0, 0, 16, 0));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(ctx);
        title.setText(HerBrand.APP_NAME + " " + HerBrand.APP_VERSION);
        title.setTextColor(pal.onContainer);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f);
        title.setTypeface(AndroidUtilities.bold());
        col.addView(title);

        String[] modes = {"Авто", "Белая", "Тёмная", "AMOLED"};
        int m = Math.max(0, Math.min(3, HerPrefs.themeSurfaceMode()));
        TextView sub = new TextView(ctx);
        sub.setText("Material You 3 · " + modes[m] + " · " + HerPlugins.enabledCount() + " плагинов");
        sub.setTextColor(pal.onContainer);
        sub.setAlpha(0.78f);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
        col.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 10));

        TextView pill = new TextView(ctx);
        pill.setText("Открыть " + HerBrand.CHANNEL_HANDLE);
        pill.setTextColor(pal.onAccent);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        pill.setTypeface(AndroidUtilities.bold());
        pill.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(7), AndroidUtilities.dp(14), AndroidUtilities.dp(7));
        pill.setBackground(HerDesign.pill(pal.accent));
        pill.setOnClickListener(v -> {
            HerM3Views.animateBounce(v);
            Browser.openUrl(ctx, HerBrand.CHANNEL_URL);
        });
        col.addView(pill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        card.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        return card;
    }
}
