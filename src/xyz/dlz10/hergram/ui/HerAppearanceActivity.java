/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.LauncherIconController;

import xyz.dlz10.hergram.HerAvatarKit;
import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerGlassLens;
import xyz.dlz10.hergram.HerPrefs;
import xyz.dlz10.hergram.HerTheme;

/**
 * Real Material You 3 Expressive Appearance Studio:
 * - Interactive live preview (morphing avatar shape, chat bubbles, 1:1 iOS 26 draggable mini dock)
 * - White / Dark / AMOLED / Auto modes + 14 curated palettes + full 360-degree HSV color picker + HEX + Monet
 * - 12 Expressive Material You avatar silhouettes (Wave, Clover, Cookie, Flower, Arch, etc.)
 * - Bottom bar studio (iOS 26 Liquid Glass / M3 Pill / Minimal No-Plaque / Stock + compact tabs)
 * - Smooth sliders for bubble radius & font size + shareable theme preset export/import
 */
public class HerAppearanceActivity extends HerM3Views.BaseM3Fragment {

    private LivePreviewCard previewCard;
    private ShapeTileView[] shapeTiles;
    private SwatchView[] swatchViews;
    private TextView colorHexLabel;
    private HerM3Views.M3HueBar hueBar;
    private LinearLayout chromaticWrap;

    @Override
    protected String getM3Title() {
        return "Редактор темы";
    }

    @Override
    protected String getM3Subtitle() {
        return "Material You 3 · Все цвета · iOS 26 Glass";
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        HerDesign.Palette pal = HerDesign.palette();

        // 1. Live Interactive Preview Card
        previewCard = new LivePreviewCard(ctx);
        root.addView(previewCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 8));

        // 2. Surface Mode & Colors
        root.addView(HerM3Views.sectionLabel(ctx, "Режим и цвета (Material You 3)"));
        LinearLayout themeCard = HerM3Views.card(ctx);

        TextView modeHint = makeSubLabel(ctx, "Поверхность интерфейса");
        themeCard.addView(modeHint, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 6, 4, 6));

        String[] surfaceModes = {"Авто", "Белая", "Тёмная", "AMOLED"};
        themeCard.addView(new HerM3Views.M3SegmentedBar(ctx, surfaceModes, HerPrefs.themeSurfaceMode(), idx -> {
            HerPrefs.setThemeSurfaceMode(idx);
            HerPrefs.setVioletTheme(true);
            HerTheme.applySurfaceModeAndRefresh(this);
            rebuildScreen();
        }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        themeCard.addView(HerM3Views.divider(ctx));
        themeCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_palette,
                "Палитра Material You 3",
                "Тональные поверхности, акценты и пузыри",
                HerPrefs.violetTheme(), on -> {
                    HerPrefs.setVioletTheme(on);
                    HerTheme.applyLiveRefresh(this);
                    rebuildScreen();
                }));

        if (Build.VERSION.SDK_INT >= 31 && HerPrefs.violetTheme()) {
            themeCard.addView(HerM3Views.divider(ctx));
            themeCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_wallpaper,
                    "Цвета обоев (Monet)",
                    "Динамический акцент из системных обоев",
                    HerPrefs.useWallpaperMonet(), on -> {
                        HerPrefs.setUseWallpaperMonet(on);
                        HerTheme.applyLiveRefresh(this);
                        rebuildScreen();
                    }));
        }

        if (HerPrefs.violetTheme() && !HerPrefs.useWallpaperMonet()) {
            themeCard.addView(HerM3Views.divider(ctx));

            LinearLayout colorHeader = new LinearLayout(ctx);
            colorHeader.setOrientation(LinearLayout.HORIZONTAL);
            colorHeader.setGravity(Gravity.CENTER_VERTICAL);
            colorHeader.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(6));

            TextView colTitle = new TextView(ctx);
            colTitle.setText("Любой цвет спектра");
            colTitle.setTextColor(pal.ink);
            colTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
            colTitle.setTypeface(AndroidUtilities.bold());
            colorHeader.addView(colTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            colorHexLabel = new TextView(ctx);
            colorHexLabel.setText(formatSeedBadge(HerPrefs.themeSeed()));
            colorHexLabel.setTextColor(pal.onContainer);
            colorHexLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
            colorHexLabel.setTypeface(AndroidUtilities.bold());
            colorHexLabel.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
            colorHexLabel.setBackground(HerDesign.pill(pal.container));
            colorHeader.addView(colorHexLabel);
            themeCard.addView(colorHeader);

            // 14 Expressive Scallop Seed Swatches (2 rows x 7 cols)
            themeCard.addView(buildSwatchGrid(ctx), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 8));

            // Full 360° HSV Spectrum Bar
            hueBar = new HerM3Views.M3HueBar(ctx, HerPrefs.themeSeed(),
                    liveColor -> {
                        if (colorHexLabel != null) {
                            colorHexLabel.setText(String.format("#%06X", (liveColor & 0xFFFFFF)));
                        }
                        if (previewCard != null) {
                            previewCard.previewCustomSeed(liveColor);
                        }
                    },
                    commitColor -> {
                        HerPrefs.setThemeSeed(commitColor);
                        HerTheme.applyLiveRefresh(this);
                        rebuildScreen();
                    });
            themeCard.addView(hueBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 42, 0, 2, 0, 6));

            themeCard.addView(HerM3Views.divider(ctx));
            String hexNow = String.format("#%06X", (HerPrefs.themeSeed() & 0xFFFFFF));
            themeCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_code,
                    "Ввести свой HEX-цвет",
                    "Точный оттенок по коду (например #5D8A2F)",
                    hexNow,
                    this::openHexDialog));
        }

        if (HerPrefs.violetTheme()) {
            themeCard.addView(HerM3Views.divider(ctx));
            TextView contrastHint = makeSubLabel(ctx, "Насыщенность тонов");
            themeCard.addView(contrastHint, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 10, 4, 6));
            String[] contrastLabels = {"Пастель", "Стандарт", "Яркий"};
            themeCard.addView(new HerM3Views.M3SegmentedBar(ctx, contrastLabels, HerPrefs.themeContrast(), idx -> {
                HerPrefs.setThemeContrast(idx);
                HerTheme.applyLiveRefresh(this);
                rebuildScreen();
            }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }
        root.addView(themeCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 3. Avatar Shapes (12 Material You 3 Expressive Silhouettes)
        root.addView(HerM3Views.sectionLabel(ctx, "Форма аватарок (12 стилей Material You)"));
        LinearLayout shapeCard = HerM3Views.card(ctx);
        shapeCard.addView(buildShapeGrid(ctx), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 6));
        root.addView(shapeCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(HerM3Views.footerHint(ctx, "Применяется ко всем аватаркам в списке чатов, профилях и сообщениях."));

        // 4. Bottom Navigation Bar Studio (1:1 iPhone iOS 26 Liquid Glass)
        root.addView(HerM3Views.sectionLabel(ctx, "Нижняя панель и навигация"));
        LinearLayout navCard = HerM3Views.card(ctx);

        TextView navStyleLabel = makeSubLabel(ctx, "Стиль панели вкладок");
        navCard.addView(navStyleLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 6, 4, 6));

        String[] navStyles = {"iOS 26", "M3 Pill", "Без плашки", "Сток"};
        navCard.addView(new HerM3Views.M3SegmentedBar(ctx, navStyles, HerPrefs.navBarStyle(), idx -> {
            HerPrefs.setNavBarStyle(idx);
            if (chromaticWrap != null) {
                chromaticWrap.setVisibility(idx == HerPrefs.NAV_IOS26_GLASS ? View.VISIBLE : View.GONE);
            }
            if (previewCard != null) previewCard.syncState();
            notifyNavChanged();
        }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        chromaticWrap = new LinearLayout(ctx);
        chromaticWrap.setOrientation(LinearLayout.VERTICAL);
        chromaticWrap.setVisibility(HerPrefs.navBarStyle() == HerPrefs.NAV_IOS26_GLASS ? View.VISIBLE : View.GONE);
        chromaticWrap.addView(HerM3Views.divider(ctx));
        TextView prismLabel = makeSubLabel(ctx, "Преломление стекла при движении");
        chromaticWrap.addView(prismLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 10, 4, 6));
        String[] prismLabels = {"Мягкое", "Как iPhone", "Яркое"};
        chromaticWrap.addView(new HerM3Views.M3SegmentedBar(ctx, prismLabels, HerPrefs.glassChromaticLevel(), idx -> {
            HerPrefs.setGlassChromaticLevel(idx);
            if (previewCard != null) previewCard.syncState();
        }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        navCard.addView(chromaticWrap);

        navCard.addView(HerM3Views.divider(ctx));
        navCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_blur_on,
                "Убрать нижнюю плашку-градиент",
                "Удаляет размытую подложку снизу за панелью",
                HerPrefs.hideBottomFade(), on -> {
                    HerPrefs.setHideBottomFade(on);
                    notifyNavChanged();
                }));

        navCard.addView(HerM3Views.divider(ctx));
        navCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_tab,
                "Компактные вкладки (без подписей)",
                "Оставляет только чистые иконки в нижней панели",
                HerPrefs.compactTabs(), on -> {
                    HerPrefs.setCompactTabs(on);
                    if (previewCard != null) previewCard.syncState();
                    notifyNavChanged();
                }));
        root.addView(navCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(HerM3Views.footerHint(ctx, "Потяните пальцем по вкладкам в превью выше или на главном экране — капля Liquid Glass следует за пальцем 1 в 1 как на iPhone."));

        // 5. Chat Geometry Sliders
        root.addView(HerM3Views.sectionLabel(ctx, "Геометрия и текст чатов"));
        LinearLayout geomCard = HerM3Views.card(ctx);
        geomCard.addView(new HerM3Views.M3SliderRow(ctx, "Скругление пузырей", 2, 26, SharedConfig.bubbleRadius, " dp", val -> {
            SharedConfig.bubbleRadius = val;
            SharedConfig.saveConfig();
            if (previewCard != null) previewCard.syncState();
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewWallpapper);
        }));
        geomCard.addView(HerM3Views.divider(ctx));
        geomCard.addView(new HerM3Views.M3SliderRow(ctx, "Размер шрифта чата", 12, 22, SharedConfig.fontSize, " sp", val -> {
            SharedConfig.fontSize = val;
            SharedConfig.fontSizeIsDefault = false;
            SharedConfig.ivFontSize = val;
            SharedConfig.saveConfig();
            if (previewCard != null) previewCard.syncState();
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
        }));
        if (HerPrefs.violetTheme()) {
            geomCard.addView(HerM3Views.divider(ctx));
            TextView tintLabel = makeSubLabel(ctx, "Насыщенность исходящих пузырей");
            geomCard.addView(tintLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 10, 4, 6));
            String[] tints = {"Нежная", "Средняя", "Насыщенная"};
            geomCard.addView(new HerM3Views.M3SegmentedBar(ctx, tints, HerPrefs.bubbleTintStrength(), idx -> {
                HerPrefs.setBubbleTintStrength(idx);
                HerTheme.invalidateCache();
                if (previewCard != null) previewCard.syncState();
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
            }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }
        root.addView(geomCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 6. Launcher Icons
        root.addView(HerM3Views.sectionLabel(ctx, "Иконка приложения"));
        LinearLayout iconCard = HerM3Views.card(ctx);
        iconCard.addView(buildIconGrid(ctx), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 6));
        root.addView(iconCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 7. Theme Preset Share (Export / Import)
        root.addView(HerM3Views.sectionLabel(ctx, "Пресеты темы"));
        LinearLayout presetCard = HerM3Views.card(ctx);
        presetCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_link,
                "Экспортировать код темы",
                "Скопировать цвета, режим, форму аватарок и панель",
                "Копия", () -> {
                    String code = HerTheme.exportPresetCode();
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("HerGram Theme", code));
                    }
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Код темы скопирован в буфер обмена").show();
                }));
        presetCard.addView(HerM3Views.divider(ctx));
        presetCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_tune,
                "Импортировать код темы",
                "Вставить пресет HGTHEME:... от другого пользователя",
                "Вставить", () -> HerM3Views.showInputDialog(ctx,
                        "Импорт темы HerGram",
                        "Вставьте строку пресета вида HGTHEME:...",
                        "",
                        "HGTHEME:6750A4:...",
                        "Применить",
                        text -> {
                            if (HerTheme.importPresetCode(text)) {
                                HerTheme.applySurfaceModeAndRefresh(this);
                                rebuildScreen();
                                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Пресет темы применён").show();
                            } else {
                                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Некорректный код пресета").show();
                            }
                        })));
        root.addView(presetCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private TextView makeSubLabel(Context ctx, String text) {
        HerDesign.Palette pal = HerDesign.palette();
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(pal.inkMuted);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        tv.setTypeface(AndroidUtilities.bold());
        return tv;
    }

    private String formatSeedBadge(int seed) {
        for (int i = 0; i < HerTheme.SEEDS.length; i++) {
            if ((HerTheme.SEEDS[i] & 0xFFFFFF) == (seed & 0xFFFFFF)) {
                return HerTheme.SEED_NAMES[i];
            }
        }
        return String.format("#%06X", (seed & 0xFFFFFF));
    }

    private View buildSwatchGrid(Context ctx) {
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        swatchViews = new SwatchView[HerTheme.SEEDS.length];
        int cur = HerPrefs.themeSeed() & 0xFFFFFF;
        int cols = 7;
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= HerTheme.SEEDS.length) break;
                final int seed = HerTheme.SEEDS[idx];
                SwatchView sw = new SwatchView(ctx, seed, (seed & 0xFFFFFF) == cur);
                sw.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    HerM3Views.animateBounce(v);
                    HerPrefs.setThemeSeed(seed);
                    HerTheme.applyLiveRefresh(this);
                    rebuildScreen();
                });
                swatchViews[idx] = sw;
                row.addView(sw, LayoutHelper.createLinear(0, 44, 1f, 2, 3, 2, 3));
            }
            grid.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        }
        return grid;
    }

    private View buildShapeGrid(Context ctx) {
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        int count = HerAvatarKit.SHAPE_NAMES.length;
        shapeTiles = new ShapeTileView[count];
        int current = HerPrefs.avatarShape();
        int cols = 4;
        for (int r = 0; r < (count + cols - 1) / cols; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= count) break;
                ShapeTileView tile = new ShapeTileView(ctx, idx, HerAvatarKit.SHAPE_NAMES[idx], idx == current);
                tile.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    HerPrefs.setAvatarShape(idx);
                    for (int k = 0; k < shapeTiles.length; k++) {
                        if (shapeTiles[k] != null) shapeTiles[k].setSelectedShape(k == idx);
                    }
                    HerM3Views.animateBounce(v);
                    if (previewCard != null) {
                        previewCard.syncState();
                        previewCard.popAvatar();
                    }
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, 0);
                });
                shapeTiles[idx] = tile;
                row.addView(tile, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 3, 4, 3, 4));
            }
            grid.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        }
        return grid;
    }

    private View buildIconGrid(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
        int cols = 2;
        for (int r = 0; r < (icons.length + cols - 1) / cols; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= icons.length) {
                    row.addView(new View(ctx), LayoutHelper.createLinear(0, 1, 1f));
                    break;
                }
                final LauncherIconController.LauncherIcon icon = icons[idx];
                boolean active = LauncherIconController.isEnabled(icon);
                TextView pill = new TextView(ctx);
                pill.setText(LocaleController.getString(icon.title));
                pill.setGravity(Gravity.CENTER);
                pill.setSingleLine(true);
                pill.setEllipsize(TextUtils.TruncateAt.END);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                pill.setTypeface(AndroidUtilities.bold());
                pill.setTextColor(active ? pal.onAccent : pal.ink);
                pill.setBackground(HerDesign.squircle(active ? pal.accent : pal.surfaceAlt, 16));
                pill.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(11), AndroidUtilities.dp(10), AndroidUtilities.dp(11));
                pill.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    HerM3Views.animateBounce(v);
                    LauncherIconController.setIcon(icon);
                    rebuildScreen();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Иконка приложения обновлена").show();
                });
                row.addView(pill, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 4, 4, 4, 4));
            }
            grid.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        }
        return grid;
    }

    private void openHexDialog() {
        Context ctx = getContext();
        if (ctx == null) return;
        HerM3Views.showInputDialog(ctx,
                "Свой HEX-цвет",
                "Введите 6 символов HEX (например 5D8A2F или #1B6CA8)",
                String.format("#%06X", (HerPrefs.themeSeed() & 0xFFFFFF)),
                "#6750A4",
                "Применить",
                raw -> {
                    String s = raw.replace("#", "").trim();
                    try {
                        int c = (int) Long.parseLong("FF" + s, 16);
                        HerPrefs.setThemeSeed(c);
                        HerTheme.applyLiveRefresh(this);
                        rebuildScreen();
                    } catch (Throwable ignored) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Некорректный формат HEX").show();
                    }
                });
    }

    private void notifyNavChanged() {
        try {
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
        } catch (Throwable ignored) {
        }
        if (parentLayout != null) {
            parentLayout.rebuildAllFragmentViews(false, false);
        }
    }

    /**
     * Expressive scalloped swatch dot for Material You 3 seed selection.
     */
    private static final class SwatchView extends View {
        private final int seedColor;
        private final boolean selected;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Path cachedPath;
        private int cachedSize = -1;

        SwatchView(Context ctx, int seedColor, boolean selected) {
            super(ctx);
            this.seedColor = seedColor;
            this.selected = selected;
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(AndroidUtilities.dpf2(2.4f));
            checkPaint.setStyle(Paint.Style.STROKE);
            checkPaint.setStrokeCap(Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(Paint.Join.ROUND);
            checkPaint.setStrokeWidth(AndroidUtilities.dpf2(2.3f));
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            int size = Math.min(w, h);
            if (size <= 0) return;
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = size * 0.42f;

            if (selected) {
                if (cachedPath == null || cachedSize != size) {
                    cachedSize = size;
                    cachedPath = HerDesign.buildScallopPath(cx, cy, r * 1.06f, 10);
                }
                fillPaint.setColor(seedColor);
                canvas.drawPath(cachedPath, fillPaint);

                HerDesign.Palette pal = HerDesign.palette();
                ringPaint.setColor(pal.ink);
                canvas.drawPath(cachedPath, ringPaint);

                checkPaint.setColor(ColorUtils.calculateLuminance(seedColor) > 0.55 ? 0xFF1A1A1A : Color.WHITE);
                float u = size * 0.14f;
                canvas.drawLine(cx - u * 0.85f, cy + u * 0.05f, cx - u * 0.15f, cy + u * 0.72f, checkPaint);
                canvas.drawLine(cx - u * 0.15f, cy + u * 0.72f, cx + u * 0.95f, cy - u * 0.55f, checkPaint);
            } else {
                fillPaint.setColor(seedColor);
                canvas.drawCircle(cx, cy, r * 0.90f, fillPaint);
            }
        }
    }

    /**
     * Visual avatar shape selector tile drawing the exact Material You silhouette.
     */
    private static final class ShapeTileView extends LinearLayout {
        private final int shapeId;
        private boolean selectedShape;
        private final View glyphView;
        private final TextView labelView;

        ShapeTileView(Context ctx, int shapeId, String name, boolean selected) {
            super(ctx);
            this.shapeId = shapeId;
            this.selectedShape = selected;
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(8), AndroidUtilities.dp(4), AndroidUtilities.dp(8));

            glyphView = new View(ctx) {
                private final Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Path shapePath = new Path();

                @Override
                protected void onDraw(@NonNull Canvas canvas) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w <= 0 || h <= 0) return;
                    HerDesign.Palette pal = HerDesign.palette();
                    float r = Math.min(w, h) * 0.44f;
                    HerAvatarKit.buildShapePath(shapePath, shapeId, w * 0.5f, h * 0.5f, r, r);
                    fillP.setColor(selectedShape ? pal.accent : pal.container);
                    canvas.drawPath(shapePath, fillP);
                    if (selectedShape) {
                        strokeP.setStyle(Paint.Style.STROKE);
                        strokeP.setStrokeWidth(AndroidUtilities.dpf2(1.5f));
                        strokeP.setColor(pal.onAccent);
                        canvas.drawPath(shapePath, strokeP);
                    }
                }
            };
            addView(glyphView, LayoutHelper.createLinear(40, 40, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 5));

            labelView = new TextView(ctx);
            labelView.setText(name);
            labelView.setGravity(Gravity.CENTER);
            labelView.setSingleLine(true);
            labelView.setEllipsize(TextUtils.TruncateAt.END);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
            labelView.setTypeface(AndroidUtilities.bold());
            addView(labelView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            syncAppearance();
        }

        void setSelectedShape(boolean sel) {
            if (selectedShape == sel) return;
            selectedShape = sel;
            syncAppearance();
        }

        private void syncAppearance() {
            HerDesign.Palette pal = HerDesign.palette();
            setBackground(HerDesign.squircle(selectedShape ? pal.container : pal.surfaceAlt, 18));
            labelView.setTextColor(selectedShape ? pal.onContainer : pal.inkMuted);
            glyphView.invalidate();
        }
    }

    /**
     * Live Interactive Material You 3 + 1:1 iPhone iOS 26 Liquid Glass preview card.
     */
    private static final class LivePreviewCard extends LinearLayout {
        private final View avatarView;
        private final TextView titleView;
        private final TextView subtitleView;
        private final TextView inBubbleView;
        private final TextView outBubbleView;
        private final LinearLayout chatSurface;
        private final MiniGlassDock miniDock;

        private HerTheme.TonalScheme previewScheme;

        LivePreviewCard(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setClipChildren(false);
            setClipToPadding(false);
            setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14));

            LinearLayout headerRow = new LinearLayout(context);
            headerRow.setOrientation(HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            avatarView = new View(context) {
                private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint txtPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Path clipPath = new Path();

                @Override
                protected void onDraw(@NonNull Canvas canvas) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w <= 0 || h <= 0) return;
                    HerTheme.TonalScheme s = previewScheme != null ? previewScheme : HerTheme.scheme();
                    float cx = w * 0.5f;
                    float cy = h * 0.5f;
                    float r = Math.min(w, h) * 0.46f;
                    HerAvatarKit.buildShapePath(clipPath, HerPrefs.avatarShape(), cx, cy, r, r);
                    bgPaint.setColor(s.primary);
                    canvas.drawPath(clipPath, bgPaint);

                    txtPaint.setColor(s.onPrimary);
                    txtPaint.setTypeface(AndroidUtilities.bold());
                    txtPaint.setTextAlign(Paint.Align.CENTER);
                    txtPaint.setTextSize(AndroidUtilities.dp(17));
                    Paint.FontMetrics fm = txtPaint.getFontMetrics();
                    canvas.drawText("H", cx, cy - (fm.ascent + fm.descent) * 0.5f, txtPaint);
                }
            };
            headerRow.addView(avatarView, LayoutHelper.createLinear(46, 46, Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

            LinearLayout titleCol = new LinearLayout(context);
            titleCol.setOrientation(VERTICAL);
            titleView = new TextView(context);
            titleView.setText("HerGram Studio");
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setSingleLine(true);
            titleCol.addView(titleView);

            subtitleView = new TextView(context);
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
            subtitleView.setSingleLine(true);
            subtitleView.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(subtitleView);
            headerRow.addView(titleCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
            addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

            chatSurface = new LinearLayout(context);
            chatSurface.setOrientation(VERTICAL);
            chatSurface.setClipChildren(false);
            chatSurface.setClipToPadding(false);
            chatSurface.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12));

            inBubbleView = new TextView(context);
            inBubbleView.setPadding(AndroidUtilities.dp(13), AndroidUtilities.dp(9), AndroidUtilities.dp(13), AndroidUtilities.dp(9));
            chatSurface.addView(inBubbleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT, 0, 0, 32, 8));

            outBubbleView = new TextView(context);
            outBubbleView.setPadding(AndroidUtilities.dp(13), AndroidUtilities.dp(9), AndroidUtilities.dp(13), AndroidUtilities.dp(9));
            chatSurface.addView(outBubbleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.RIGHT, 32, 0, 0, 12));

            miniDock = new MiniGlassDock(context);
            chatSurface.addView(miniDock, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 54, Gravity.CENTER_HORIZONTAL));

            addView(chatSurface, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            syncState();
        }

        void popAvatar() {
            avatarView.animate().cancel();
            avatarView.setScaleX(0.82f);
            avatarView.setScaleY(0.82f);
            avatarView.animate().scaleX(1f).scaleY(1f).setDuration(280)
                    .setInterpolator(new OvershootInterpolator(2.1f)).start();
        }

        void previewCustomSeed(int seed) {
            previewScheme = HerTheme.buildScheme(seed, HerTheme.isEffectiveDark(), HerTheme.isAmoled(), HerPrefs.themeContrast());
            applyScheme(previewScheme, seed);
        }

        void syncState() {
            previewScheme = HerTheme.scheme();
            applyScheme(previewScheme, HerTheme.activeSeed());
        }

        private void applyScheme(HerTheme.TonalScheme s, int seed) {
            setBackground(HerDesign.squircle(s.surface, 26f));
            chatSurface.setBackground(HerDesign.squircle(s.bg, 20f));

            titleView.setTextColor(s.ink);
            subtitleView.setTextColor(s.inkMuted);

            String[] modeNames = {"Авто", "Белая", "Тёмная", "AMOLED"};
            int m = Math.max(0, Math.min(3, HerPrefs.themeSurfaceMode()));
            int shapeIdx = Math.max(0, Math.min(HerAvatarKit.SHAPE_NAMES.length - 1, HerPrefs.avatarShape()));
            String hex = String.format("#%06X", (seed & 0xFFFFFF));
            subtitleView.setText(modeNames[m] + " · " + hex + " · " + HerAvatarKit.SHAPE_NAMES[shapeIdx]);

            float radDp = Math.max(4f, Math.min(22f, SharedConfig.bubbleRadius * 0.85f));
            float textSp = Math.max(11.5f, Math.min(16.5f, SharedConfig.fontSize * 0.84f));
            String ts = HerPrefs.showSeconds() ? "  14:25:09" : "  14:25";

            inBubbleView.setText("Material You 3 без лишнего шума" + ts);
            inBubbleView.setBackground(HerDesign.squircle(s.inBubble, radDp));
            inBubbleView.setTextColor(s.ink);
            inBubbleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSp);

            outBubbleView.setText("iOS 26 Liquid Glass и любой цвет" + ts);
            outBubbleView.setBackground(HerDesign.squircle(s.outBubble, radDp));
            outBubbleView.setTextColor(s.ink);
            outBubbleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSp);

            avatarView.invalidate();
            miniDock.syncTheme(s);
        }
    }

    /**
     * Interactive 1:1 mini bottom dock supporting BOTH tap and horizontal finger-scrubbing.
     */
    private static final class MiniGlassDock extends LinearLayout {
        private final HerGlassLens lens;
        private final LinearLayout[] tabs = new LinearLayout[3];
        private final ImageView[] icons = new ImageView[3];
        private final TextView[] labels = new TextView[3];
        private int selectedIndex = 0;
        private HerTheme.TonalScheme scheme;

        private boolean scrubbing;
        private float downX;
        private float touchSlop;
        private int lastScrubIndex = -1;

        MiniGlassDock(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER);
            setClipChildren(false);
            setClipToPadding(false);
            int pad = AndroidUtilities.dp(5);
            setPadding(pad, pad, pad, pad);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop() * 0.55f;
            lens = new HerGlassLens(this);

            int[] iconRes = {R.drawable.hergram_ic_chat_bubble, R.drawable.hergram_ic_person, R.drawable.hergram_ic_tune};
            String[] names = {"Чаты", "Профиль", "Меню"};
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                LinearLayout tab = new LinearLayout(context);
                tab.setOrientation(VERTICAL);
                tab.setGravity(Gravity.CENTER);

                ImageView iv = new ImageView(context);
                iv.setImageResource(iconRes[i]);
                iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                tab.addView(iv, LayoutHelper.createLinear(20, 20));

                TextView tv = new TextView(context);
                tv.setText(names[i]);
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.5f);
                tv.setTypeface(AndroidUtilities.bold());
                tab.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

                tab.setOnClickListener(v -> selectTab(idx, true));
                tabs[i] = tab;
                icons[i] = iv;
                labels[i] = tv;
                addView(tab, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f));
            }
        }

        private void selectTab(int idx, boolean animate) {
            selectedIndex = idx;
            syncTabVisuals();
            if (HerGlassLens.isEnabled()) {
                lens.animateToView(tabs[idx], animate);
            }
            invalidate();
        }

        void syncTheme(HerTheme.TonalScheme s) {
            this.scheme = s;
            int style = HerPrefs.navBarStyle();
            if (style == HerPrefs.NAV_MINIMAL_NO_PLAQUE) {
                setBackground(null);
            } else {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(AndroidUtilities.dp(27));
                bg.setColor(s.dark
                        ? ColorUtils.setAlphaComponent(s.surfaceHigh, 215)
                        : ColorUtils.setAlphaComponent(0xFFFFFFFF, 238));
                bg.setStroke(Math.max(1, AndroidUtilities.dp(0.8f)),
                        ColorUtils.setAlphaComponent(s.outline, s.dark ? 90 : 120));
                setBackground(bg);
            }
            syncTabVisuals();
            if (HerGlassLens.isEnabled()) {
                lens.ensureTargetSynced(tabs[selectedIndex]);
            }
            invalidate();
        }

        private void syncTabVisuals() {
            HerTheme.TonalScheme s = scheme != null ? scheme : HerTheme.scheme();
            boolean compact = HerPrefs.compactTabs();
            boolean stock = HerPrefs.navBarStyle() == HerPrefs.NAV_STOCK;
            for (int i = 0; i < tabs.length; i++) {
                boolean sel = i == selectedIndex;
                int tint = sel ? s.textAccent : s.inkMuted;
                icons[i].setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN));
                labels[i].setTextColor(tint);
                labels[i].setVisibility(compact ? GONE : VISIBLE);
                if (stock && sel) {
                    tabs[i].setBackground(HerDesign.pill(ColorUtils.setAlphaComponent(s.textAccent, s.dark ? 45 : 30)));
                } else {
                    tabs[i].setBackground(null);
                }
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (!HerGlassLens.isEnabled()) {
                return super.dispatchTouchEvent(ev);
            }
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = ev.getX();
                scrubbing = false;
                lastScrubIndex = selectedIndex;
                lens.onTouchDown();
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            } else if (action == MotionEvent.ACTION_MOVE) {
                float dx = Math.abs(ev.getX() - downX);
                if (!scrubbing && dx > touchSlop) {
                    scrubbing = true;
                    float w = tabs[selectedIndex].getWidth();
                    float cx = clampCx(ev.getX(), w);
                    lens.onDragStart(tabs[selectedIndex], cx, w);
                    animate().scaleX(1.018f).scaleY(1.018f).setDuration(140).start();
                }
                if (scrubbing) {
                    float w = tabs[selectedIndex].getWidth();
                    float cx = clampCx(ev.getX(), w);
                    lens.onDragMove(cx, w);
                    int over = tabIndexAt(ev.getX());
                    if (over >= 0 && over != lastScrubIndex) {
                        lastScrubIndex = over;
                        selectedIndex = over;
                        syncTabVisuals();
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                if (scrubbing) {
                    scrubbing = false;
                    animate().scaleX(1f).scaleY(1f).setDuration(180).start();
                    lens.onDragEnd(tabs[selectedIndex]);
                    return true;
                }
                lens.onTouchUpOrCancel();
            }
            return super.dispatchTouchEvent(ev);
        }

        private float clampCx(float rawX, float w) {
            float min = getPaddingLeft() + w * 0.5f;
            float max = getWidth() - getPaddingRight() - w * 0.5f;
            return Math.max(min, Math.min(max, rawX));
        }

        private int tabIndexAt(float x) {
            for (int i = 0; i < tabs.length; i++) {
                if (x >= tabs[i].getX() && x <= tabs[i].getX() + tabs[i].getWidth()) {
                    return i;
                }
            }
            return selectedIndex;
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
            final boolean lensOn = HerGlassLens.isEnabled();
            if (lensOn) {
                lens.ensureTargetSynced(tabs[selectedIndex]);
                lens.drawBase(canvas, this, getPaddingTop(), getPaddingBottom());
            }
            super.dispatchDraw(canvas);
            if (lensOn && HerGlassLens.isGlassStyle() && lens.isReady()) {
                int save = canvas.save();
                canvas.clipPath(lens.getDropletPath());
                lens.drawMagnifierBackdrop(canvas);
                float mag = lens.getOpticalMagnification();
                float shiftX = lens.getRefractionShiftX();
                canvas.translate(shiftX, 0f);
                canvas.scale(mag, mag, lens.getCenterX(), lens.getCenterY());
                super.dispatchDraw(canvas);
                canvas.restoreToCount(save);
                lens.drawOverGlass(canvas);
            }
        }

        @Override
        protected boolean drawChild(@NonNull Canvas canvas, View child, long drawingTime) {
            return super.drawChild(canvas, child, drawingTime);
        }
    }
}
