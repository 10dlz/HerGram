/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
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
 * HerMax Appearance, Color Seed, Monet Wallpaper, Avatar Shapes, and Launcher Icons.
 */
public class HerAppearanceActivity extends UniversalFragment {

    private static final int ID_VIOLET = 1;
    private static final int ID_MONET = 2;
    private static final int ID_SHAPE_BASE = 10;
    private static final int ID_ICON_BASE = 30;

    @Override
    protected CharSequence getTitle() {
        return "Оформление и иконки";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Тема HerMax Material You 3"));
        items.add(UItem.asButtonCheck(ID_VIOLET, "Фиолетовая тема HerMax", "Палитра #633FA8 для акцентов и чатов")
                .setChecked(HerPrefs.violetTheme()));
        if (Build.VERSION.SDK_INT >= 31 && HerPrefs.violetTheme()) {
            items.add(UItem.asButtonCheck(ID_MONET, "Цвета обоев (Android 12+)", "Автоподбор оттенка под обои системы")
                    .setChecked(HerPrefs.useWallpaperMonet()));
        }
        Context ctx = getContext();
        if (ctx != null && HerPrefs.violetTheme() && !HerPrefs.useWallpaperMonet()) {
            items.add(UItem.asCustom(buildSeedRow(ctx)));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Форма аватарок"));
        String[] shapes = {"Круг (стандарт)", "Сквиркл HerMax", "Волна 12 (фирменная)", "Скруглённая карточка"};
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
        items.add(UItem.asShadow("Иконка сменится на главном экране в течение нескольких секунд."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_VIOLET) {
            HerPrefs.setVioletTheme(!HerPrefs.violetTheme());
            rebuildParent();
        } else if (item.id == ID_MONET) {
            HerPrefs.setUseWallpaperMonet(!HerPrefs.useWallpaperMonet());
            rebuildParent();
        } else if (item.id >= ID_SHAPE_BASE && item.id < ID_SHAPE_BASE + 10) {
            HerPrefs.setAvatarShape(item.id - ID_SHAPE_BASE);
            rebuildParent();
        } else if (item.id >= ID_ICON_BASE) {
            int idx = item.id - ID_ICON_BASE;
            LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
            if (idx >= 0 && idx < icons.length) {
                LauncherIconController.setIcon(icons[idx]);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(org.telegram.messenger.R.raw.info, "Иконка выбрана").show();
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void rebuildParent() {
        listView.adapter.update(true);
        if (parentLayout != null) {
            parentLayout.rebuildAllFragmentViews(true, true);
        }
    }

    private View buildSeedRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
        int current = HerPrefs.themeSeed();
        for (int seed : HerTheme.SEEDS) {
            HerDesign.EmblemView dot = new HerDesign.EmblemView(ctx, seed, current == seed ? Color.WHITE : seed, HerDesign.GLYPH_H);
            dot.setOnClickListener(v -> {
                HerPrefs.setThemeSeed(seed);
                dot.spin(180f);
                rebuildParent();
            });
            row.addView(dot, LayoutHelper.createLinear(42, 42, 6, 0, 6, 0));
        }
        return row;
    }
}
