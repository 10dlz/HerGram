/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.LauncherIconController;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerPrefs;
import xyz.dlz10.hergram.HerTheme;

/**
 * Extended Material You 3 Appearance, 10 Seed Palettes + Custom HEX, Bubble Tint & Radius,
 * Chat Font Size, 8 Avatar Shapes, and Launcher Icons.
 */
public class HerAppearanceActivity extends UniversalFragment {

    private static final int ID_VIOLET = 1;
    private static final int ID_MONET = 2;
    private static final int ID_CUSTOM_HEX = 3;
    private static final int ID_BUBBLE_TINT = 4;
    private static final int ID_BUBBLE_RADIUS = 5;
    private static final int ID_CHAT_FONT = 6;
    private static final int ID_SHAPE_BASE = 10;
    private static final int ID_ICON_BASE = 30;

    @Override
    protected CharSequence getTitle() {
        return "Оформление и иконки";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Тема HerMax Material You 3"));
        items.add(UItem.asButtonCheck(ID_VIOLET, "Палитра HerMax", "Перекрашивает акценты, кнопки и пузыри")
                .setChecked(HerPrefs.violetTheme()));
        if (Build.VERSION.SDK_INT >= 31 && HerPrefs.violetTheme()) {
            items.add(UItem.asButtonCheck(ID_MONET, "Цвета обоев (Android 12+)", "Автоподбор оттенка под обои системы")
                    .setChecked(HerPrefs.useWallpaperMonet()));
        }
        Context ctx = getContext();
        if (ctx != null && HerPrefs.violetTheme() && !HerPrefs.useWallpaperMonet()) {
            items.add(UItem.asCustom(buildSeedRow(ctx)));
            String hexStr = String.format("#%06X", (HerPrefs.themeSeed() & 0xFFFFFF));
            items.add(UItem.asButton(ID_CUSTOM_HEX, R.drawable.hergram_ic_palette, "Свой HEX-цвет темы", hexStr));
        }
        if (HerPrefs.violetTheme()) {
            String[] tints = {"Нежная (30%)", "Средняя (48%)", "Насыщенная (72%)"};
            items.add(UItem.asButton(ID_BUBBLE_TINT, R.drawable.hergram_ic_format_paint,
                    "Насыщенность пузырей чата", tints[HerPrefs.bubbleTintStrength()]));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Геометрия и текст чатов"));
        items.add(UItem.asButton(ID_BUBBLE_RADIUS, R.drawable.hergram_ic_chat_bubble,
                "Скругление пузырей сообщений", SharedConfig.bubbleRadius + " dp"));
        items.add(UItem.asButton(ID_CHAT_FONT, R.drawable.hergram_ic_font_download,
                "Размер текста в чатах", SharedConfig.fontSize + " sp"));
        items.add(UItem.asShadow("Нажимайте на пункты, чтобы переключать скругление (4 / 10 / 17 / 22 dp) и шрифт (13–20 sp)."));

        items.add(UItem.asHeader("Форма аватарок (8 стилей)"));
        String[] shapes = {
                "Круг (стандарт)",
                "Сквиркл HerMax",
                "Волна 12 (фирменная)",
                "Скруглённая карточка",
                "Шестигранник (Гексагон)",
                "Кристалл (Даймонд)",
                "Сердечко",
                "Звезда (8 лучей)"
        };
        for (int i = 0; i < shapes.length; i++) {
            items.add(UItem.asRadio(ID_SHAPE_BASE + i, shapes[i]).setChecked(HerPrefs.avatarShape() == i));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Иконка приложения (HerMax)"));
        LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
        for (int i = 0; i < icons.length; i++) {
            items.add(UItem.asRadio(ID_ICON_BASE + i, LocaleController.getString(icons[i].title))
                    .setChecked(LauncherIconController.isEnabled(icons[i])));
        }
        items.add(UItem.asShadow("Иконка обновится на главном экране в течение нескольких секунд."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_VIOLET) {
            HerPrefs.setVioletTheme(!HerPrefs.violetTheme());
            rebuildParent();
        } else if (item.id == ID_MONET) {
            HerPrefs.setUseWallpaperMonet(!HerPrefs.useWallpaperMonet());
            rebuildParent();
        } else if (item.id == ID_CUSTOM_HEX) {
            openHexDialog();
        } else if (item.id == ID_BUBBLE_TINT) {
            HerPrefs.setBubbleTintStrength((HerPrefs.bubbleTintStrength() + 1) % 3);
            rebuildParent();
        } else if (item.id == ID_BUBBLE_RADIUS) {
            int[] rads = {4, 10, 17, 22};
            int next = rads[0];
            for (int i = 0; i < rads.length; i++) {
                if (rads[i] == SharedConfig.bubbleRadius) {
                    next = rads[(i + 1) % rads.length];
                    break;
                }
            }
            SharedConfig.bubbleRadius = next;
            SharedConfig.saveConfig();
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewWallpapper);
            listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Скругление: " + next + " dp").show();
        } else if (item.id == ID_CHAT_FONT) {
            int[] sizes = {13, 15, 16, 18, 20};
            int next = sizes[2];
            for (int i = 0; i < sizes.length; i++) {
                if (sizes[i] == SharedConfig.fontSize) {
                    next = sizes[(i + 1) % sizes.length];
                    break;
                }
            }
            SharedConfig.fontSize = next;
            SharedConfig.fontSizeIsDefault = false;
            SharedConfig.ivFontSize = next;
            SharedConfig.saveConfig();
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
            listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Шрифт чата: " + next + " sp").show();
        } else if (item.id >= ID_SHAPE_BASE && item.id < ID_SHAPE_BASE + 12) {
            HerPrefs.setAvatarShape(item.id - ID_SHAPE_BASE);
            rebuildParent();
        } else if (item.id >= ID_ICON_BASE) {
            int idx = item.id - ID_ICON_BASE;
            LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
            if (idx >= 0 && idx < icons.length) {
                LauncherIconController.setIcon(icons[idx]);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Иконка выбрана").show();
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void openHexDialog() {
        Context ctx = getContext();
        if (ctx == null) return;
        EditText edit = new EditText(ctx);
        edit.setHint("#633FA8");
        edit.setText(String.format("#%06X", (HerPrefs.themeSeed() & 0xFFFFFF)));
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        edit.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(12), AndroidUtilities.dp(16), AndroidUtilities.dp(12));

        new AlertDialog.Builder(ctx)
                .setTitle("Свой HEX-цвет акцента")
                .setMessage("Введите 6 символов HEX (например 8E6FE6 или #EC4899)")
                .setView(edit)
                .setPositiveButton("Применить", (d, w) -> {
                    String s = edit.getText().toString().trim().replace("#", "");
                    try {
                        int c = (int) Long.parseLong("FF" + s, 16);
                        HerPrefs.setThemeSeed(c);
                        rebuildParent();
                    } catch (Throwable ignored) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Некорректный HEX-цвет").show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void rebuildParent() {
        listView.adapter.update(true);
        if (parentLayout != null) {
            parentLayout.rebuildAllFragmentViews(true, true);
        }
    }

    private View buildSeedRow(Context ctx) {
        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
        int current = HerPrefs.themeSeed();
        for (int i = 0; i < HerTheme.SEEDS.length; i++) {
            final int seed = HerTheme.SEEDS[i];
            HerDesign.EmblemView dot = new HerDesign.EmblemView(
                    ctx, seed, 0, current == seed ? Color.WHITE : seed, HerDesign.GLYPH_H, HerDesign.CREST_SCALLOP);
            dot.setOnClickListener(v -> {
                HerPrefs.setThemeSeed(seed);
                dot.spin(180f);
                rebuildParent();
            });
            row.addView(dot, LayoutHelper.createLinear(42, 42, 5, 0, 5, 0));
        }
        scroll.addView(row);
        return scroll;
    }
}
