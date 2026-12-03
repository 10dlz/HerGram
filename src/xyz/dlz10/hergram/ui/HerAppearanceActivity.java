/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.LauncherIconController;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerAvatarKit;
import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerGlassLens;
import xyz.dlz10.hergram.HerPrefs;
import xyz.dlz10.hergram.HerTheme;

/**
 * Extended Material You 3 Appearance, interactive live preview, iOS 26 Liquid Glass tab lens,
 * 10 Seed Palettes + Custom HEX, Bubble Tint & Radius, Chat Font Size, 8 Avatar Shapes, and Launcher Icons.
 */
public class HerAppearanceActivity extends UniversalFragment {

    private static final int ID_VIOLET = 1;
    private static final int ID_MONET = 2;
    private static final int ID_CUSTOM_HEX = 3;
    private static final int ID_BUBBLE_TINT = 4;
    private static final int ID_BUBBLE_RADIUS = 5;
    private static final int ID_CHAT_FONT = 6;
    private static final int ID_GLASS_LENS = 7;
    private static final int ID_GLASS_CHROMATIC = 8;
    private static final int ID_SHAPE_BASE = 10;
    private static final int ID_ICON_BASE = 30;

    private static final String[] SHAPE_NAMES = {
            "Круг (стандарт)",
            "Сквиркл HerMax",
            "Волна 12 (фирменная)",
            "Скруглённая карточка",
            "Шестигранник (Гексагон)",
            "Кристалл (Даймонд)",
            "Сердечко",
            "Звезда (8 лучей)"
    };

    private LivePreviewCard previewCard;

    @Override
    protected CharSequence getTitle() {
        return "Оформление и иконки";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getContext();
        if (ctx != null) {
            if (previewCard == null || previewCard.getContext() != ctx) {
                previewCard = new LivePreviewCard(ctx);
            }
            previewCard.syncState();
            items.add(UItem.asCustom(previewCard));
            items.add(UItem.asShadow("Живое превью — нажимайте на вкладки внизу карточки, чтобы протестировать Liquid Glass."));
        }

        items.add(UItem.asHeader("Нижняя панель (Liquid Glass iOS 26)"));
        items.add(UItem.asButtonCheck(ID_GLASS_LENS, "Жидкая линза на вкладках", "Выпуклая полупрозрачная капсула с пружинной физикой")
                .setChecked(HerPrefs.glassTabLens()));
        if (HerPrefs.glassTabLens()) {
            String[] prismLabels = {"Мягкое", "Сбалансированное", "Яркое (Prism)"};
            items.add(UItem.asButton(ID_GLASS_CHROMATIC, R.drawable.hergram_ic_looks,
                    "Радужное преломление по краям", prismLabels[HerPrefs.glassChromaticLevel()]));
        }
        items.add(UItem.asShadow("Линза плавно скользит при нажатии и увеличена по краям при перетаскивании пальцем."));

        items.add(UItem.asHeader("Тема HerMax Material You 3"));
        items.add(UItem.asButtonCheck(ID_VIOLET, "Палитра HerMax", "Перекрашивает акценты, кнопки и пузыри")
                .setChecked(HerPrefs.violetTheme()));
        if (Build.VERSION.SDK_INT >= 31 && HerPrefs.violetTheme()) {
            items.add(UItem.asButtonCheck(ID_MONET, "Цвета обоев (Android 12+)", "Автоподбор оттенка под обои системы")
                    .setChecked(HerPrefs.useWallpaperMonet()));
        }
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
        for (int i = 0; i < SHAPE_NAMES.length; i++) {
            items.add(UItem.asRadio(ID_SHAPE_BASE + i, SHAPE_NAMES[i]).setChecked(HerPrefs.avatarShape() == i));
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
        if (item.id == ID_GLASS_LENS) {
            HerPrefs.setGlassTabLens(!HerPrefs.glassTabLens());
            if (previewCard != null) previewCard.syncState();
            listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info,
                    HerPrefs.glassTabLens() ? "Liquid Glass линза включена" : "Классическая подсветка вкладок").show();
        } else if (item.id == ID_GLASS_CHROMATIC) {
            HerPrefs.setGlassChromaticLevel((HerPrefs.glassChromaticLevel() + 1) % 3);
            if (previewCard != null) previewCard.syncState();
            listView.adapter.update(true);
        } else if (item.id == ID_VIOLET) {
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
            if (previewCard != null) previewCard.syncState();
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
            if (previewCard != null) previewCard.syncState();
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
        if (previewCard != null) {
            previewCard.syncState();
        }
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

    /**
     * Interactive live Material You 3 + Liquid Glass preview card updated in real time.
     */
    private static final class LivePreviewCard extends LinearLayout {

        private final View avatarView;
        private final TextView titleView;
        private final TextView subtitleView;
        private final TextView inBubbleView;
        private final TextView outBubbleView;
        private final LinearLayout chatSurface;
        private final MiniGlassDock miniDock;

        private int activeAccent = 0xFF633FA8;
        private int activeInk = Color.WHITE;
        private int activeSubInk = 0xFFB4A9CD;

        LivePreviewCard(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setClipChildren(false);
            setClipToPadding(false);
            setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(12), AndroidUtilities.dp(14), AndroidUtilities.dp(14));

            LinearLayout headerRow = new LinearLayout(context);
            headerRow.setOrientation(HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            avatarView = new View(context) {
                private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
                private int cachedW = -1;
                private int cachedAccent;

                @Override
                protected void onDraw(Canvas canvas) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w <= 0 || h <= 0) return;
                    float cx = w * 0.5f;
                    float cy = h * 0.5f;
                    float r = Math.min(w, h) * 0.46f;
                    int save = canvas.save();
                    boolean clipped = HerAvatarKit.clipCanvasIfNeeded(canvas, cx, cy, r, r, true);
                    if (cachedW != w || cachedAccent != activeAccent) {
                        cachedW = w;
                        cachedAccent = activeAccent;
                        p.setShader(new LinearGradient(
                                0, 0, w, h,
                                activeAccent,
                                ColorUtils.blendARGB(activeAccent, 0xFFEC4899, 0.35f),
                                Shader.TileMode.CLAMP));
                    }
                    if (clipped) {
                        canvas.drawRect(0, 0, w, h, p);
                    } else {
                        canvas.drawCircle(cx, cy, r, p);
                    }
                    canvas.restoreToCount(save);

                    tp.setColor(Color.WHITE);
                    tp.setTypeface(AndroidUtilities.bold());
                    tp.setTextAlign(Paint.Align.CENTER);
                    tp.setTextSize(AndroidUtilities.dp(16));
                    Paint.FontMetrics fm = tp.getFontMetrics();
                    canvas.drawText("H", cx, cy - (fm.ascent + fm.descent) * 0.5f, tp);
                }
            };
            headerRow.addView(avatarView, LayoutHelper.createLinear(42, 42, Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

            LinearLayout titleCol = new LinearLayout(context);
            titleCol.setOrientation(VERTICAL);
            titleView = new TextView(context);
            titleView.setText("HerGram Preview");
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(titleView);

            subtitleView = new TextView(context);
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
            subtitleView.setSingleLine(true);
            subtitleView.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(subtitleView);
            headerRow.addView(titleCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            HerDesign.EmblemView badge = new HerDesign.EmblemView(
                    context, 0xFF7B4EFF, 0xFFEC4899, Color.WHITE, HerDesign.GLYPH_SPARKLES, HerDesign.CREST_SCALLOP);
            headerRow.addView(badge, LayoutHelper.createLinear(26, 26, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
            addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

            chatSurface = new LinearLayout(context);
            chatSurface.setOrientation(VERTICAL);
            chatSurface.setClipChildren(false);
            chatSurface.setClipToPadding(false);
            chatSurface.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(12));

            inBubbleView = new TextView(context);
            inBubbleView.setText("Смотри, как меняются форма, цвет и стекло ✨");
            inBubbleView.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
            chatSurface.addView(inBubbleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT, 0, 0, 36, 7));

            outBubbleView = new TextView(context);
            outBubbleView.setText("Material You 3 + линза iOS 26 💜");
            outBubbleView.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
            chatSurface.addView(outBubbleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.RIGHT, 36, 0, 0, 10));

            miniDock = new MiniGlassDock(context);
            chatSurface.addView(miniDock, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48, Gravity.CENTER_HORIZONTAL));

            addView(chatSurface, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            syncState();
        }

        void syncState() {
            boolean dark = Theme.isCurrentThemeDark();
            int seed = HerTheme.isEnabled() ? HerTheme.activeSeed() : 0xFF633FA8;
            activeAccent = HerTheme.isEnabled()
                    ? (dark ? ColorUtils.blendARGB(seed, 0xFFEADFFF, 0.35f) : seed)
                    : Theme.getColor(Theme.key_featuredStickers_addButton);

            int cardBg = dark
                    ? ColorUtils.blendARGB(0xFF1A1529, seed, HerTheme.isEnabled() ? 0.16f : 0.04f)
                    : ColorUtils.blendARGB(0xFFF6F1FF, seed, HerTheme.isEnabled() ? 0.09f : 0.02f);
            int strokeColor = ColorUtils.setAlphaComponent(activeAccent, dark ? 75 : 55);
            setBackground(HerDesign.outlineSquircle(cardBg, strokeColor, 1f, 0f));

            int chatBg = dark
                    ? ColorUtils.blendARGB(0xFF110D1D, seed, HerTheme.isEnabled() ? 0.14f : 0.03f)
                    : ColorUtils.blendARGB(0xFFECE4FC, seed, HerTheme.isEnabled() ? 0.12f : 0.03f);
            chatSurface.setBackground(HerDesign.squircle(chatBg, 18f));

            activeInk = dark ? 0xFFF2EDFF : 0xFF1D1431;
            activeSubInk = dark ? 0xFFB8ACCE : 0xFF5D4F7A;
            titleView.setTextColor(activeInk);

            int shapeIdx = Math.max(0, Math.min(SHAPE_NAMES.length - 1, HerPrefs.avatarShape()));
            String seedLabel = HerTheme.isEnabled()
                    ? (HerPrefs.useWallpaperMonet() && Build.VERSION.SDK_INT >= 31
                        ? "Monet Обои"
                        : String.format("#%06X", (HerPrefs.themeSeed() & 0xFFFFFF)))
                    : "Стандарт";
            subtitleView.setText(seedLabel + " · " + SHAPE_NAMES[shapeIdx]);
            subtitleView.setTextColor(activeSubInk);

            float radDp = Math.max(4f, Math.min(20f, SharedConfig.bubbleRadius * 0.85f));
            float textSp = Math.max(11.5f, Math.min(16.5f, SharedConfig.fontSize * 0.84f));

            int inBg = dark ? 0xFF231D36 : 0xFFFFFFFF;
            inBubbleView.setBackground(HerDesign.squircle(inBg, radDp));
            inBubbleView.setTextColor(activeInk);
            inBubbleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSp);

            int outBg = HerTheme.isEnabled()
                    ? HerTheme.mapColor(Theme.key_chat_outBubble, 0xFF4C3384)
                    : (dark ? 0xFF324668 : 0xFFE3F2FD);
            outBubbleView.setBackground(HerDesign.squircle(outBg, radDp));
            outBubbleView.setTextColor(activeInk);
            outBubbleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSp);

            avatarView.invalidate();
            miniDock.syncTheme(dark, activeAccent, activeInk);
        }
    }

    private static final class MiniGlassDock extends LinearLayout {

        private final HerGlassLens lens;
        private final TextView[] tabs = new TextView[3];
        private int selectedIndex = 0;

        MiniGlassDock(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER);
            setClipChildren(false);
            setClipToPadding(false);
            int pad = AndroidUtilities.dp(5);
            setPadding(pad, pad, pad, pad);
            lens = new HerGlassLens(this);

            String[] labels = {"Чаты", "Контакты", "Профиль"};
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                TextView tv = new TextView(context);
                tv.setText(labels[i]);
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
                tv.setTypeface(AndroidUtilities.bold());
                tv.setOnClickListener(v -> {
                    selectedIndex = idx;
                    syncTabLabels();
                    if (HerGlassLens.isEnabled()) {
                        lens.animateToView(tv, true);
                    }
                    invalidate();
                });
                tabs[i] = tv;
                addView(tv, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f));
            }
        }

        private boolean darkMode = true;
        private int accentColor = 0xFF633FA8;
        private int inkColor = Color.WHITE;

        void syncTheme(boolean dark, int accent, int ink) {
            darkMode = dark;
            accentColor = accent;
            inkColor = ink;
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(AndroidUtilities.dp(24));
            bg.setColor(dark ? 0x55221B36 : 0xCCFFFFFF);
            bg.setStroke(AndroidUtilities.dp(1), ColorUtils.setAlphaComponent(accent, dark ? 70 : 45));
            setBackground(bg);
            syncTabLabels();
            if (HerGlassLens.isEnabled()) {
                lens.ensureTargetSynced(tabs[selectedIndex]);
            }
            invalidate();
        }

        private void syncTabLabels() {
            boolean glass = HerGlassLens.isEnabled();
            for (int i = 0; i < tabs.length; i++) {
                boolean sel = i == selectedIndex;
                tabs[i].setTextColor(sel ? accentColor : ColorUtils.setAlphaComponent(inkColor, 175));
                if (!glass && sel) {
                    tabs[i].setBackground(HerDesign.pill(ColorUtils.setAlphaComponent(accentColor, darkMode ? 45 : 30)));
                } else {
                    tabs[i].setBackground(null);
                }
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (HerGlassLens.isEnabled()) {
                lens.ensureTargetSynced(tabs[selectedIndex]);
            }
        }

        @Override
        protected void dispatchDraw(@NonNull Canvas canvas) {
            if (HerGlassLens.isEnabled()) {
                lens.ensureTargetSynced(tabs[selectedIndex]);
                lens.draw(canvas, this, getPaddingTop(), getPaddingBottom());
            }
            super.dispatchDraw(canvas);
        }

        @Override
        protected boolean drawChild(@NonNull Canvas canvas, View child, long drawingTime) {
            if (HerGlassLens.isEnabled() && child != null) {
                float s = lens.childOpticalScale(child);
                if (s > 1.001f) {
                    int save = canvas.save();
                    canvas.scale(s, s, child.getX() + child.getWidth() * 0.5f, child.getY() + child.getHeight() * 0.5f);
                    boolean res = super.drawChild(canvas, child, drawingTime);
                    canvas.restoreToCount(save);
                    return res;
                }
            }
            return super.drawChild(canvas, child, drawingTime);
        }
    }
}
