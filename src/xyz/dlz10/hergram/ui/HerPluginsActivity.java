/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.util.List;
import java.util.Map;

import xyz.dlz10.hergram.HerDesign;
import xyz.dlz10.hergram.HerFocusTracker;
import xyz.dlz10.hergram.HerPlugins;
import xyz.dlz10.hergram.HerPrefs;

/**
 * Material You 3 Expressive Plugins Studio:
 * - Enable/disable built-in & user plugins
 * - Permanent Unicode font selector
 * - Macro editor (add/remove ;;shortcuts)
 * - No-code Custom Plugin Creator (replace / regex / /command / prefix-suffix)
 * - Shareable HERPLUGIN:... export & import + live command cheatsheet
 */
public class HerPluginsActivity extends HerM3Views.BaseM3Fragment {

    @Override
    protected String getM3Title() {
        return "Плагины";
    }

    @Override
    protected String getM3Subtitle() {
        return "Движок макросов, команд и фильтров v2.4";
    }

    @Override
    protected void buildM3Content(Context ctx, LinearLayout root) {
        HerDesign.Palette pal = HerDesign.palette();
        List<HerPlugins.PluginEntry> plugins = HerPlugins.all();
        int active = HerPlugins.enabledCount();

        // 1. Hero Banner + Quick Creator / Importer
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(HerDesign.squircle(pal.container, 28));
        hero.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18));

        LinearLayout topRow = new LinearLayout(ctx);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout hCol = new LinearLayout(ctx);
        hCol.setOrientation(LinearLayout.VERTICAL);
        TextView hTitle = new TextView(ctx);
        hTitle.setText("HerPlugins " + active + " / " + plugins.size());
        hTitle.setTextColor(pal.onContainer);
        hTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19.5f);
        hTitle.setTypeface(AndroidUtilities.bold());
        hCol.addView(hTitle);

        TextView hSub = new TextView(ctx);
        hSub.setText("Срабатываний: " + HerFocusTracker.getPluginsTotal() + " · Поддержка своих плагинов и HERPLUGIN:");
        hSub.setTextColor(pal.onContainer);
        hSub.setAlpha(0.78f);
        hSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        hCol.addView(hSub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 3, 0, 0));
        topRow.addView(hCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        hero.addView(topRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView createBtn = new TextView(ctx);
        createBtn.setText("+ Создать плагин");
        createBtn.setTextColor(pal.onAccent);
        createBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        createBtn.setTypeface(AndroidUtilities.bold());
        createBtn.setGravity(Gravity.CENTER);
        createBtn.setBackground(HerDesign.pill(pal.accent));
        createBtn.setOnClickListener(v -> {
            HerM3Views.animateBounce(v);
            showCreatePluginDialog(ctx);
        });
        btnRow.addView(createBtn, LayoutHelper.createLinear(0, 42, 1.25f, 0, 0, 8, 0));

        TextView importBtn = new TextView(ctx);
        importBtn.setText("Импорт");
        importBtn.setTextColor(pal.ink);
        importBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        importBtn.setTypeface(AndroidUtilities.bold());
        importBtn.setGravity(Gravity.CENTER);
        importBtn.setBackground(HerDesign.pill(pal.surface));
        importBtn.setOnClickListener(v -> {
            HerM3Views.animateBounce(v);
            HerM3Views.showInputDialog(ctx,
                    "Импорт плагина",
                    "Вставьте код HERPLUGIN:... или JSON плагина",
                    "",
                    "HERPLUGIN:...",
                    "Установить",
                    raw -> {
                        HerPlugins.PluginEntry res = HerPlugins.importPlugin(raw);
                        if (res != null) {
                            rebuildScreen();
                            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Установлен плагин: " + res.name).show();
                        } else {
                            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Некорректный формат плагина").show();
                        }
                    });
        });
        btnRow.addView(importBtn, LayoutHelper.createLinear(0, 42, 0.85f));
        hero.addView(btnRow);
        root.addView(hero, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 6));

        // 2. Active Unicode Font Selector (Live effect on outgoing text)
        root.addView(HerM3Views.sectionLabel(ctx, "Авто-шрифт сообщений (Плагин шрифтов)"));
        LinearLayout fontCard = HerM3Views.card(ctx);
        int curFont = HerPrefs.activeFontStyle();
        int cols = 4;
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= HerPlugins.FONT_NAMES.length) break;
                boolean sel = idx == curFont;
                TextView pill = new TextView(ctx);
                pill.setText(HerPlugins.FONT_NAMES[idx]);
                pill.setGravity(Gravity.CENTER);
                pill.setSingleLine(true);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
                pill.setTypeface(AndroidUtilities.bold());
                pill.setTextColor(sel ? pal.onAccent : pal.ink);
                pill.setBackground(HerDesign.squircle(sel ? pal.accent : pal.surfaceAlt, 14));
                pill.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10));
                pill.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    HerPrefs.setActiveFontStyle(idx);
                    rebuildScreen();
                });
                row.addView(pill, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 3, 4, 3, 4));
            }
            fontCard.addView(row);
        }
        root.addView(fontCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 3. Built-in Plugins
        root.addView(HerM3Views.sectionLabel(ctx, "Встроенные модули плагинов"));
        LinearLayout builtInCard = HerM3Views.card(ctx);
        boolean firstBi = true;
        for (HerPlugins.PluginEntry p : plugins) {
            if (!p.builtIn) continue;
            if (!firstBi) builtInCard.addView(HerM3Views.divider(ctx));
            firstBi = false;
            builtInCard.addView(HerM3Views.switchRow(ctx, pickIcon(p.category),
                    p.name, p.description, p.enabled, on -> HerPlugins.setEnabled(p.id, on)));
        }
        builtInCard.addView(HerM3Views.divider(ctx));
        builtInCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_code,
                "Добавить свой макрос (;;ключ → текст)",
                "Активных макросов: " + HerPlugins.getMacros().size(),
                "+ Макрос",
                () -> showAddMacroDialog(ctx)));
        root.addView(builtInCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 4. Custom User Plugins (if any)
        boolean hasCustom = false;
        for (HerPlugins.PluginEntry p : plugins) {
            if (!p.builtIn) { hasCustom = true; break; }
        }
        root.addView(HerM3Views.sectionLabel(ctx, "Пользовательские плагины"));
        LinearLayout customCard = HerM3Views.card(ctx);
        if (!hasCustom) {
            customCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_extension,
                    "Создать свой первый плагин",
                    "Свои /команды, автозамены слов, Regex или подписи к сообщениям",
                    "Создать",
                    () -> showCreatePluginDialog(ctx)));
        } else {
            boolean firstC = true;
            for (HerPlugins.PluginEntry p : plugins) {
                if (p.builtIn) continue;
                if (!firstC) customCard.addView(HerM3Views.divider(ctx));
                firstC = false;
                customCard.addView(HerM3Views.switchRow(ctx, R.drawable.hergram_ic_extension,
                        p.name + " · " + p.author,
                        p.description,
                        p.enabled,
                        on -> HerPlugins.setEnabled(p.id, on)));
                LinearLayout ops = new LinearLayout(ctx);
                ops.setOrientation(LinearLayout.HORIZONTAL);
                ops.setPadding(AndroidUtilities.dp(54), 0, AndroidUtilities.dp(4), AndroidUtilities.dp(10));

                TextView shareBtn = makeChip(ctx, pal, "Код HERPLUGIN:", pal.container, pal.onContainer);
                shareBtn.setOnClickListener(v -> {
                    String code = HerPlugins.exportPluginCode(p);
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("HerGram Plugin", code));
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Код плагина скопирован").show();
                });
                ops.addView(shareBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 8, 0));

                TextView delBtn = makeChip(ctx, pal, "Удалить", pal.surfaceAlt, pal.inkMuted);
                delBtn.setOnClickListener(v -> HerM3Views.showConfirmDialog(ctx,
                        "Удалить плагин?",
                        "Плагин «" + p.name + "» будет удалён с устройства.",
                        "Удалить",
                        () -> {
                            HerPlugins.deleteCustomPlugin(p.id);
                            rebuildScreen();
                        }));
                ops.addView(delBtn);
                customCard.addView(ops);
            }
        }
        root.addView(customCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 5. Commands & Macros Cheatsheet
        root.addView(HerM3Views.sectionLabel(ctx, "Шпаргалка команд (нажмите для копии)"));
        LinearLayout helpCard = HerM3Views.card(ctx);
        String[][] examples = {
                {"=250*1.15", "Калькулятор прямо при отправке (= и /calc)"},
                {"/roll 100", "Случайное число, /coin, /choose а | б, /8ball"},
                {"/small привет мир", "Шрифты: /small, /bold, /italic, /mono, /fraktur, /wide"},
                {"/mock текст", "Магия: /mock (лесенка), /rev, /zalgo, /uwu"},
                {"/b64 секрет", "Шифры: /b64, /hex, /rot13, /bin (декодер в меню)"},
                {";;shrug", "Макросы (;;shrug, ;;table, ;;lenny) и %date% / %time%"},
        };
        for (int i = 0; i < examples.length; i++) {
            if (i > 0) helpCard.addView(HerM3Views.divider(ctx));
            final String cmd = examples[i][0];
            helpCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_terminal,
                    cmd, examples[i][1], "Копия", () -> {
                        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("HerGram Command", cmd));
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Команда скопирована: " + cmd).show();
                    }));
        }
        for (Map.Entry<String, String> m : HerPlugins.getMacros().entrySet()) {
            helpCard.addView(HerM3Views.divider(ctx));
            helpCard.addView(HerM3Views.navRow(ctx, R.drawable.hergram_ic_tag,
                    m.getKey() + " → " + m.getValue(),
                    "Нажмите, чтобы удалить макрос",
                    "Удалить", () -> {
                        HerPlugins.putMacro(m.getKey(), null);
                        rebuildScreen();
                    }));
        }
        root.addView(helpCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private int pickIcon(String category) {
        if ("privacy".equals(category)) return R.drawable.hergram_ic_shield_person;
        return R.drawable.hergram_ic_extension;
    }

    private TextView makeChip(Context ctx, HerDesign.Palette pal, String text, int bg, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(6), AndroidUtilities.dp(12), AndroidUtilities.dp(6));
        tv.setBackground(HerDesign.pill(bg));
        return tv;
    }

    private void showAddMacroDialog(Context ctx) {
        HerM3Views.showInputDialog(ctx,
                "Новый макрос",
                "Формат: триггер = готовый текст (например ;;tg = Подписывайся!)",
                ";;tag = @HerDlz10",
                ";;ключ = текст",
                "Сохранить",
                raw -> {
                    int eq = raw.indexOf('=');
                    if (eq <= 0 || eq >= raw.length() - 1) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Укажите формат: ключ = текст").show();
                        return;
                    }
                    String k = raw.substring(0, eq).trim();
                    String v = raw.substring(eq + 1).trim();
                    HerPlugins.putMacro(k, v);
                    rebuildScreen();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Макрос сохранён").show();
                });
    }

    private void showCreatePluginDialog(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 28));
        card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        TextView t = new TextView(ctx);
        t.setText("Конструктор плагина");
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18.5f);
        t.setTypeface(AndroidUtilities.bold());
        card.addView(t, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        final int[] catIdx = {0};
        final String[] cats = {"custom_replace", "custom_command", "custom_affix"};
        String[] catLabels = {"Замена", "/Команда", "Подпись"};
        card.addView(new HerM3Views.M3SegmentedBar(ctx, catLabels, 0, i -> catIdx[0] = i),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        EditText nameEt = makeEdit(ctx, pal, "Название (например Подпись HerGram)");
        card.addView(nameEt, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText trigEt = makeEdit(ctx, pal, "Триггер / /команда / префикс");
        card.addView(trigEt, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText replEt = makeEdit(ctx, pal, "Результат (%args%, %date%, %time%)");
        card.addView(replEt, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = new TextView(ctx);
        cancel.setText("Отмена");
        cancel.setTextColor(pal.ink);
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        cancel.setTypeface(AndroidUtilities.bold());
        cancel.setGravity(Gravity.CENTER);
        cancel.setBackground(HerDesign.pill(pal.surfaceAlt));
        cancel.setOnClickListener(v -> dialog.dismiss());
        row.addView(cancel, LayoutHelper.createLinear(0, 44, 1f, 0, 0, 10, 0));

        TextView save = new TextView(ctx);
        save.setText("Создать");
        save.setTextColor(pal.onAccent);
        save.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        save.setTypeface(AndroidUtilities.bold());
        save.setGravity(Gravity.CENTER);
        save.setBackground(HerDesign.pill(pal.accent));
        save.setOnClickListener(v -> {
            String nm = nameEt.getText() != null ? nameEt.getText().toString().trim() : "";
            String tr = trigEt.getText() != null ? trigEt.getText().toString() : "";
            String rp = replEt.getText() != null ? replEt.getText().toString() : "";
            if (TextUtils.isEmpty(tr) && TextUtils.isEmpty(rp)) {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Заполните триггер или результат").show();
                return;
            }
            HerPlugins.createCustomPlugin(nm, "@HerDlz_user", tr + " → " + rp, cats[catIdx[0]], tr, rp);
            dialog.dismiss();
            rebuildScreen();
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Плагин создан и включён").show();
        });
        row.addView(save, LayoutHelper.createLinear(0, 44, 1.2f));
        card.addView(row);

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(324), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    private EditText makeEdit(Context ctx, HerDesign.Palette pal, String hint) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setTextColor(pal.ink);
        et.setHintTextColor(pal.inkMuted);
        et.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        et.setSingleLine(true);
        et.setBackground(HerDesign.squircle(pal.surfaceAlt, 14));
        et.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(11), AndroidUtilities.dp(12), AndroidUtilities.dp(11));
        return et;
    }
}
