/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Components.LayoutHelper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Modular HerGram Plugin Engine (v2.4):
 * - 8 deeply integrated built-in plugins (Calc/Random, Unicode Fonts, Fun Transforms, Cipher Vault,
 *   Macros & Snippets, Sponsored AdBlocker, Link Armor, Variables)
 * - Custom user-created & shareable plugins (replace / regex / custom /command / prefix-suffix)
 * - HERPLUGIN:... & hergram://plugin?data=... import/export + Firebase RTDB community plugin sync
 * - In-chat quick launcher sheet
 */
public final class HerPlugins {

    private static final String FILE = "hergram_plugins_v1.json";
    private static final String PLUGIN_PREFIX = "HERPLUGIN:";
    private static final Random RNG = new SecureRandom();

    public static final String[] FONT_NAMES = {
            "Обычный",
            "ꜱᴍᴀʟʟ ᴄᴀᴘs",
            "𝐁𝐨𝐥𝐝",
            "𝐼𝑡𝑎𝑙𝑖𝑐",
            "𝙼𝚘𝚗𝚘",
            "𝔉𝔯𝔞𝔨𝔱𝔲𝔯",
            "Ⓑⓤⓑⓑⓛⓔ",
            "Ｗｉｄｅ"
    };

    public static final class PluginEntry {
        public final String id;
        public String name;
        public String author;
        public String description;
        public String category; // transform, privacy, custom_replace, custom_command, custom_affix
        public boolean builtIn;
        public boolean enabled;
        public String trigger;
        public String replacement;
        public JSONObject config;

        PluginEntry(String id, String name, String author, String description, String category,
                    boolean builtIn, boolean enabled, String trigger, String replacement, JSONObject config) {
            this.id = id;
            this.name = name;
            this.author = author;
            this.description = description;
            this.category = category;
            this.builtIn = builtIn;
            this.enabled = enabled;
            this.trigger = trigger != null ? trigger : "";
            this.replacement = replacement != null ? replacement : "";
            this.config = config != null ? config : new JSONObject();
        }

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", id);
                o.put("name", name);
                o.put("author", author);
                o.put("description", description);
                o.put("category", category);
                o.put("builtIn", builtIn);
                o.put("enabled", enabled);
                o.put("trigger", trigger);
                o.put("replacement", replacement);
                o.put("config", config != null ? config : new JSONObject());
            } catch (Throwable ignored) {
            }
            return o;
        }
    }

    private static final Map<String, PluginEntry> PLUGINS = Collections.synchronizedMap(new LinkedHashMap<>());
    private static volatile boolean loaded;

    private HerPlugins() {
    }

    public static void ensureLoaded() {
        if (loaded) return;
        synchronized (HerPlugins.class) {
            if (loaded) return;
            seedBuiltIns();
            loadFromDisk();
            loaded = true;
        }
    }

    private static void seedBuiltIns() {
        registerBuiltIn("calc_eval", "Калькулятор и Рандом", "@HerDlz",
                "Решает =2+2*15 и /calc (...), а также /roll, /coin, /choose, /8ball, /uuid",
                "transform", true, "", "");
        registerBuiltIn("font_studio", "Unicode Шрифты", "@HerDlz",
                "7 стилей текста: /small, /bold, /italic, /mono, /fraktur, /bubble, /wide или постоянный авто-стиль",
                "transform", true, "", "");
        registerBuiltIn("fun_transforms", "Текстовая магия", "@HerDlz",
                "Команды /mock (лесенка), /rev (переворот), /zalgo (глитч), /uwu, /vapor",
                "transform", true, "", "");
        registerBuiltIn("cipher_vault", "Крипто-Сейф", "@HerDlz",
                "Шифровка /b64, /hex, /rot13, /bin при отправке и авто-дешифратор в Инспекторе сообщений",
                "transform", true, "", "");

        JSONObject macroCfg = new JSONObject();
        try {
            JSONObject map = new JSONObject();
            map.put(";;shrug", "¯\\_(ツ)_/¯");
            map.put(";;table", "(╯°□°)╯︵ ┻━┻");
            map.put(";;lenny", "( ͡° ͜ʖ ͡°)");
            map.put(";;hergram", "HerGram v" + HerBrand.APP_VERSION);
            map.put(";;gm", "Доброе утро!");
            map.put(";;ok", "Принял, сейчас гляну");
            macroCfg.put("macros", map);
        } catch (Throwable ignored) {
        }
        registerBuiltIn("text_macros", "Макросы и Переменные", "@HerDlz",
                "Автозамена сокращений (;;shrug, ;;table...) и переменных %date%, %time% прямо при отправке",
                "transform", true, "", "", macroCfg);

        registerBuiltIn("ad_blocker", "Анти-Реклама (No Ads)", "@HerDlz",
                "Полностью скрывает рекламные посты Telegram (Sponsored Messages) в каналах и ботах",
                "privacy", HerPrefs.noSponsoredAds(), "", "");

        registerBuiltIn("link_armor", "Броня ссылок (CleanLink)", "@HerDlz",
                "Вырезает трекеры utm_*, fbclid, yclid, igshid, si= перед переходом",
                "privacy", HerPrefs.cleanShareLinks(), "", "");

        registerBuiltIn("ghost_stories", "Анонимные истории", "@HerDlz",
                "Просмотр чужих историй без отправки отметки «просмотрено» на сервер",
                "privacy", HerPrefs.ghostStories(), "", "");
    }

    private static void registerBuiltIn(String id, String name, String author, String desc,
                                        String cat, boolean defEnabled, String trig, String repl) {
        registerBuiltIn(id, name, author, desc, cat, defEnabled, trig, repl, new JSONObject());
    }

    private static void registerBuiltIn(String id, String name, String author, String desc,
                                        String cat, boolean defEnabled, String trig, String repl, JSONObject cfg) {
        PLUGINS.put(id, new PluginEntry(id, name, author, desc, cat, true, defEnabled, trig, repl, cfg));
    }

    private static void loadFromDisk() {
        try {
            File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
            if (!f.exists()) return;
            byte[] data = new byte[(int) f.length()];
            try (FileInputStream in = new FileInputStream(f)) {
                int r = in.read(data);
                if (r <= 0) return;
                JSONArray arr = new JSONArray(new String(data, 0, r, StandardCharsets.UTF_8));
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String id = o.optString("id", "").trim();
                    if (id.isEmpty()) continue;
                    PluginEntry existing = PLUGINS.get(id);
                    if (existing != null && existing.builtIn) {
                        existing.enabled = o.optBoolean("enabled", existing.enabled);
                        if (o.has("config")) {
                            JSONObject cfg = o.optJSONObject("config");
                            if (cfg != null) existing.config = cfg;
                        }
                    } else {
                        PluginEntry custom = new PluginEntry(
                                id,
                                o.optString("name", "Плагин"),
                                o.optString("author", "@user"),
                                o.optString("description", "Пользовательский плагин"),
                                o.optString("category", "custom_replace"),
                                false,
                                o.optBoolean("enabled", true),
                                o.optString("trigger", ""),
                                o.optString("replacement", ""),
                                o.optJSONObject("config")
                        );
                        PLUGINS.put(id, custom);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        syncBuiltInPrefs();
    }

    private static void syncBuiltInPrefs() {
        PluginEntry ad = PLUGINS.get("ad_blocker");
        if (ad != null) ad.enabled = HerPrefs.noSponsoredAds();
        PluginEntry link = PLUGINS.get("link_armor");
        if (link != null) link.enabled = HerPrefs.cleanShareLinks();
        PluginEntry gs = PLUGINS.get("ghost_stories");
        if (gs != null) gs.enabled = HerPrefs.ghostStories();
    }

    public static void saveAsync() {
        final JSONArray arr = new JSONArray();
        synchronized (PLUGINS) {
            for (PluginEntry p : PLUGINS.values()) {
                arr.put(p.toJson());
            }
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static List<PluginEntry> all() {
        ensureLoaded();
        syncBuiltInPrefs();
        synchronized (PLUGINS) {
            return new ArrayList<>(PLUGINS.values());
        }
    }

    public static PluginEntry get(String id) {
        ensureLoaded();
        return PLUGINS.get(id);
    }

    public static int enabledCount() {
        int cnt = 0;
        for (PluginEntry p : all()) {
            if (p.enabled) cnt++;
        }
        return cnt;
    }

    public static boolean isEnabled(String id) {
        PluginEntry p = get(id);
        return p != null && p.enabled;
    }

    public static void setEnabled(String id, boolean enabled) {
        ensureLoaded();
        PluginEntry p = PLUGINS.get(id);
        if (p == null) return;
        p.enabled = enabled;
        if ("ad_blocker".equals(id)) HerPrefs.setNoSponsoredAds(enabled);
        else if ("link_armor".equals(id)) HerPrefs.setCleanShareLinks(enabled);
        else if ("ghost_stories".equals(id)) HerPrefs.setGhostStories(enabled);
        saveAsync();
    }

    public static PluginEntry createCustomPlugin(String name, String author, String desc,
                                                   String category, String trigger, String replacement) {
        ensureLoaded();
        String cleanId = "custom_" + Long.toString(Math.abs(RNG.nextLong()), 36);
        PluginEntry p = new PluginEntry(
                cleanId,
                TextUtils.isEmpty(name) ? "Мой плагин" : name.trim(),
                TextUtils.isEmpty(author) ? "@user" : author.trim(),
                TextUtils.isEmpty(desc) ? (trigger + " → " + replacement) : desc.trim(),
                TextUtils.isEmpty(category) ? "custom_replace" : category,
                false,
                true,
                trigger,
                replacement,
                new JSONObject()
        );
        PLUGINS.put(cleanId, p);
        saveAsync();
        return p;
    }

    public static boolean deleteCustomPlugin(String id) {
        ensureLoaded();
        PluginEntry p = PLUGINS.get(id);
        if (p == null || p.builtIn) return false;
        PLUGINS.remove(id);
        saveAsync();
        return true;
    }

    public static Map<String, String> getMacros() {
        ensureLoaded();
        LinkedHashMap<String, String> out = new LinkedHashMap<>();
        PluginEntry p = PLUGINS.get("text_macros");
        if (p != null && p.config != null) {
            JSONObject obj = p.config.optJSONObject("macros");
            if (obj != null) {
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    out.put(k, obj.optString(k, ""));
                }
            }
        }
        return out;
    }

    public static void putMacro(String key, String value) {
        ensureLoaded();
        if (TextUtils.isEmpty(key)) return;
        PluginEntry p = PLUGINS.get("text_macros");
        if (p == null) return;
        try {
            if (p.config == null) p.config = new JSONObject();
            JSONObject obj = p.config.optJSONObject("macros");
            if (obj == null) {
                obj = new JSONObject();
                p.config.put("macros", obj);
            }
            if (value == null) {
                obj.remove(key.trim());
            } else {
                obj.put(key.trim(), value);
            }
            saveAsync();
        } catch (Throwable ignored) {
        }
    }

    public static String exportAllCustomJson() {
        ensureLoaded();
        JSONArray arr = new JSONArray();
        synchronized (PLUGINS) {
            for (PluginEntry p : PLUGINS.values()) {
                arr.put(p.toJson());
            }
        }
        return arr.toString();
    }

    public static String exportPluginCode(PluginEntry p) {
        if (p == null) return "";
        JSONObject clean = p.toJson();
        try {
            clean.put("builtIn", false);
        } catch (Throwable ignored) {
        }
        String b64 = Base64.encodeToString(clean.toString().getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        return PLUGIN_PREFIX + b64;
    }

    public static String extractPluginPayloadFromUri(Uri uri) {
        if (uri == null) return null;
        try {
            if ("hergram".equalsIgnoreCase(uri.getScheme())) {
                String host = uri.getHost();
                if ("plugin".equalsIgnoreCase(host)) {
                    String data = uri.getQueryParameter("data");
                    if (!TextUtils.isEmpty(data)) return data;
                    String code = uri.getQueryParameter("code");
                    if (!TextUtils.isEmpty(code)) return code;
                }
            }
            String s = uri.toString();
            int idx = s.indexOf(PLUGIN_PREFIX);
            if (idx >= 0) return s.substring(idx);
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static PluginEntry importPlugin(String raw) {
        ensureLoaded();
        if (TextUtils.isEmpty(raw)) return null;
        String clean = raw.trim();
        try {
            int pIdx = clean.indexOf(PLUGIN_PREFIX);
            if (pIdx >= 0) {
                String b64 = clean.substring(pIdx + PLUGIN_PREFIX.length()).trim();
                int sp = b64.indexOf(' ');
                if (sp > 0) b64 = b64.substring(0, sp);
                byte[] decoded = Base64.decode(b64, Base64.URL_SAFE | Base64.NO_WRAP);
                clean = new String(decoded, StandardCharsets.UTF_8);
            }
            if (clean.startsWith("[")) {
                JSONArray arr = new JSONArray(clean);
                PluginEntry last = null;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null) last = importPluginObject(o);
                }
                return last;
            }
            JSONObject o = new JSONObject(clean);
            return importPluginObject(o);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static PluginEntry importPluginObject(JSONObject o) {
        String id = o.optString("id", "").trim();
        if (id.isEmpty()) id = "custom_" + Long.toString(Math.abs(RNG.nextLong()), 36);
        PluginEntry cur = PLUGINS.get(id);
        if (cur != null && cur.builtIn) {
            cur.enabled = o.optBoolean("enabled", cur.enabled);
            if (o.has("config") && o.optJSONObject("config") != null) {
                cur.config = o.optJSONObject("config");
            }
            saveAsync();
            return cur;
        }
        PluginEntry p = new PluginEntry(
                id,
                o.optString("name", "Импорт-плагин"),
                o.optString("author", "@community"),
                o.optString("description", "Импортированный плагин"),
                o.optString("category", "custom_replace"),
                false,
                true,
                o.optString("trigger", ""),
                o.optString("replacement", ""),
                o.optJSONObject("config")
        );
        PLUGINS.put(id, p);
        saveAsync();
        return p;
    }

    public static void importAllFromBackupJson(String jsonArr) {
        importPlugin(jsonArr);
    }

    /**
     * Fetches optional community plugins from Firebase RTDB /hergram/plugins.json.
     */
    public static void fetchCommunityPlugins(OnPluginsLoaded cb) {
        Utilities.globalQueue.postRunnable(() -> {
            List<PluginEntry> result = new ArrayList<>();
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(HerBrand.PLUGINS_ENDPOINT).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(7000);
                conn.setReadTimeout(9000);
                if (conn.getResponseCode() == 200) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[2048];
                    int n;
                    try (InputStream in = conn.getInputStream()) {
                        while ((n = in.read(buf)) >= 0) bos.write(buf, 0, n);
                    }
                    String raw = bos.toString("UTF-8").trim();
                    if (raw.startsWith("[")) {
                        JSONArray arr = new JSONArray(raw);
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o != null && o.has("name")) {
                                result.add(new PluginEntry(
                                        o.optString("id", "cloud_" + i),
                                        o.optString("name"),
                                        o.optString("author", "@HerDlz"),
                                        o.optString("description", ""),
                                        o.optString("category", "custom_replace"),
                                        false,
                                        true,
                                        o.optString("trigger", ""),
                                        o.optString("replacement", ""),
                                        o.optJSONObject("config")
                                ));
                            }
                        }
                    }
                }
                conn.disconnect();
            } catch (Throwable ignored) {
            }
            AndroidUtilities.runOnUIThread(() -> {
                if (cb != null) cb.onLoaded(result);
            });
        });
    }

    public interface OnPluginsLoaded {
        void onLoaded(List<PluginEntry> list);
    }

    // =========================================================================
    // OUTGOING MESSAGE PIPELINE (Called directly before Telegram sends text)
    // =========================================================================

    public static CharSequence processOutgoingText(int account, long dialogId, CharSequence raw) {
        if (raw == null) return null;
        String src = raw.toString();
        if (src.isEmpty()) return raw;
        ensureLoaded();

        String result = src;
        boolean triggered = false;

        // 1. Custom user plugins first (so user commands & replacements have top priority)
        List<PluginEntry> snapshot = all();
        for (PluginEntry p : snapshot) {
            if (!p.enabled || p.builtIn || TextUtils.isEmpty(p.trigger)) continue;
            if ("custom_command".equals(p.category)) {
                String cmd = p.trigger.trim();
                if (!cmd.startsWith("/")) cmd = "/" + cmd;
                if (result.equalsIgnoreCase(cmd) || result.toLowerCase(Locale.ROOT).startsWith(cmd.toLowerCase(Locale.ROOT) + " ")) {
                    String args = result.length() > cmd.length() ? result.substring(cmd.length()).trim() : "";
                    result = expandVariables(p.replacement.replace("%args%", args));
                    triggered = true;
                }
            } else if ("custom_affix".equals(p.category)) {
                if (!result.startsWith("/")) {
                    String pre = TextUtils.isEmpty(p.trigger) ? "" : p.trigger;
                    String suf = TextUtils.isEmpty(p.replacement) ? "" : p.replacement;
                    result = expandVariables(pre + result + suf);
                    triggered = true;
                }
            } else { // custom_replace
                if (p.trigger.startsWith("regex:") && p.trigger.length() > 6) {
                    try {
                        String rep = result.replaceAll(p.trigger.substring(6), expandVariables(p.replacement));
                        if (!rep.equals(result)) {
                            result = rep;
                            triggered = true;
                        }
                    } catch (Throwable ignored) {
                    }
                } else if (result.contains(p.trigger)) {
                    result = result.replace(p.trigger, expandVariables(p.replacement));
                    triggered = true;
                }
            }
        }

        // 2. Built-in Macros & Variables (%date%, %time%, ;;shrug, ...)
        if (isEnabled("text_macros")) {
            String before = result;
            result = expandVariables(result);
            for (Map.Entry<String, String> e : getMacros().entrySet()) {
                String k = e.getKey();
                if (!TextUtils.isEmpty(k) && result.contains(k)) {
                    result = result.replace(k, e.getValue());
                }
            }
            if (!before.equals(result)) triggered = true;
        }

        // 3. Built-in Calculator & Randomizer
        if (isEnabled("calc_eval")) {
            String calcOut = tryCalcAndRandom(result);
            if (calcOut != null) {
                result = calcOut;
                triggered = true;
            }
        }

        // 4. Built-in Cipher Vault (/b64, /hex, /rot13, /bin)
        if (isEnabled("cipher_vault")) {
            String encOut = tryCipherCommand(result);
            if (encOut != null) {
                result = encOut;
                triggered = true;
            }
        }

        // 5. Built-in Fun Transforms (/mock, /rev, /zalgo, /uwu, /vapor)
        if (isEnabled("fun_transforms")) {
            String funOut = tryFunCommand(result);
            if (funOut != null) {
                result = funOut;
                triggered = true;
            }
        }

        // 6. Built-in Unicode Font Studio (/small, /bold, /italic, /mono, /fraktur, /bubble, /wide or always-on style)
        if (isEnabled("font_studio")) {
            String fontCmdOut = tryFontCommand(result);
            if (fontCmdOut != null) {
                result = fontCmdOut;
                triggered = true;
            } else if (HerPrefs.activeFontStyle() > 0 && !result.startsWith("/")) {
                result = applyFontStyle(result, HerPrefs.activeFontStyle());
                triggered = true;
            }
        }

        if (triggered) {
            HerFocusTracker.recordPluginTrigger();
        }
        return result.equals(src) ? raw : result;
    }

    private static String expandVariables(String text) {
        if (text == null || !text.contains("%")) return text;
        if (text.contains("%date%")) {
            text = text.replace("%date%", new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date()));
        }
        if (text.contains("%time%")) {
            text = text.replace("%time%", new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
        }
        if (text.contains("%rand%")) {
            text = text.replace("%rand%", String.valueOf(RNG.nextInt(100) + 1));
        }
        if (text.contains("%hergram%")) {
            text = text.replace("%hergram%", "HerGram v" + HerBrand.APP_VERSION);
        }
        return text;
    }

    private static String tryCalcAndRandom(String text) {
        String t = text.trim();
        if (t.equalsIgnoreCase("/coin")) {
            return RNG.nextBoolean() ? "Монета: Орёл" : "Монета: Решка";
        }
        if (t.equalsIgnoreCase("/uuid")) {
            return UUID.randomUUID().toString();
        }
        if (t.toLowerCase(Locale.ROOT).startsWith("/roll")) {
            int max = 100;
            String rest = t.substring(5).trim();
            if (!rest.isEmpty()) {
                try {
                    max = Math.max(2, Math.min(1_000_000, Integer.parseInt(rest)));
                } catch (Throwable ignored) {
                }
            }
            return "Кубик (1.." + max + "): " + (RNG.nextInt(max) + 1);
        }
        if (t.toLowerCase(Locale.ROOT).startsWith("/8ball")) {
            String[] ans = {"Определённо да", "Скорее всего", "Шансы хорошие", "Спроси позже", "Сомневаюсь", "Точно нет"};
            String q = t.substring(6).trim();
            String pick = ans[RNG.nextInt(ans.length)];
            return q.isEmpty() ? pick : q + "\nОтвет: " + pick;
        }
        if (t.toLowerCase(Locale.ROOT).startsWith("/choose ")) {
            String body = t.substring(8).trim();
            String[] opts = body.split("\\||,|\\s+или\\s+");
            ArrayList<String> clean = new ArrayList<>();
            for (String o : opts) {
                String c = o.trim();
                if (!c.isEmpty()) clean.add(c);
            }
            if (!clean.isEmpty()) {
                return "Выбор: " + clean.get(RNG.nextInt(clean.size()));
            }
        }
        String expr = null;
        boolean includeExpr = false;
        if (t.toLowerCase(Locale.ROOT).startsWith("/calc ")) {
            expr = t.substring(6).trim();
            includeExpr = true;
        } else if (t.startsWith("=") && t.length() > 1 && t.matches("=[0-9\\s+\\-*/%^().,a-zA-Z]+")) {
            expr = t.substring(1).trim();
            includeExpr = true;
        }
        if (expr != null && !expr.isEmpty()) {
            try {
                double val = evalMath(expr.replace(',', '.'));
                if (!Double.isNaN(val) && !Double.isInfinite(val)) {
                    String formatted = (Math.abs(val - Math.rint(val)) < 1e-9 && Math.abs(val) < 1e15)
                            ? String.valueOf((long) Math.rint(val))
                            : String.format(Locale.US, "%.6f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
                    return includeExpr ? (expr + " = " + formatted) : formatted;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String tryCipherCommand(String text) {
        String low = text.toLowerCase(Locale.ROOT);
        if (low.startsWith("/b64 ") && text.length() > 5) {
            String body = text.substring(5);
            return "[b64] " + Base64.encodeToString(body.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        }
        if (low.startsWith("/hex ") && text.length() > 5) {
            byte[] b = text.substring(5).getBytes(StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder("[hex] ");
            for (byte v : b) sb.append(String.format(Locale.US, "%02X", v));
            return sb.toString();
        }
        if (low.startsWith("/rot13 ") && text.length() > 7) {
            return rot13(text.substring(7));
        }
        if (low.startsWith("/bin ") && text.length() > 5) {
            byte[] b = text.substring(5).getBytes(StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(b.length, 48); i++) {
                if (i > 0) sb.append(' ');
                String bin = Integer.toBinaryString(b[i] & 0xFF);
                while (bin.length() < 8) bin = "0" + bin;
                sb.append(bin);
            }
            return sb.toString();
        }
        return null;
    }

    private static String tryFunCommand(String text) {
        String low = text.toLowerCase(Locale.ROOT);
        if (low.startsWith("/mock ") && text.length() > 6) {
            String s = text.substring(6);
            StringBuilder sb = new StringBuilder(s.length());
            boolean upper = false;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (Character.isLetter(c)) {
                    sb.append(upper ? Character.toUpperCase(c) : Character.toLowerCase(c));
                    upper = !upper;
                } else sb.append(c);
            }
            return sb.toString();
        }
        if (low.startsWith("/rev ") && text.length() > 5) {
            return new StringBuilder(text.substring(5)).reverse().toString();
        }
        if (low.startsWith("/zalgo ") && text.length() > 7) {
            String marks = "\u030d\u030e\u0304\u0305\u033f\u0311\u0306\u0310\u0352\u0336\u0337\u0338\u0323\u0324\u0325";
            String s = text.substring(7);
            StringBuilder sb = new StringBuilder(s.length() * 3);
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                sb.append(c);
                if (!Character.isWhitespace(c)) {
                    for (int k = 0; k < 2; k++) {
                        sb.append(marks.charAt(RNG.nextInt(marks.length())));
                    }
                }
            }
            return sb.toString();
        }
        if (low.startsWith("/uwu ") && text.length() > 5) {
            return text.substring(5)
                    .replace('r', 'w').replace('R', 'W')
                    .replace('l', 'w').replace('L', 'W')
                    .replace("р", "в").replace("л", "в") + " uwu";
        }
        if (low.startsWith("/vapor ") && text.length() > 7) {
            return applyFontStyle(text.substring(7), 7);
        }
        return null;
    }

    private static String tryFontCommand(String text) {
        String low = text.toLowerCase(Locale.ROOT);
        if (low.startsWith("/small ") && text.length() > 7) return applyFontStyle(text.substring(7), 1);
        if (low.startsWith("/bold ") && text.length() > 6) return applyFontStyle(text.substring(6), 2);
        if (low.startsWith("/italic ") && text.length() > 8) return applyFontStyle(text.substring(8), 3);
        if (low.startsWith("/mono ") && text.length() > 6) return applyFontStyle(text.substring(6), 4);
        if (low.startsWith("/fraktur ") && text.length() > 9) return applyFontStyle(text.substring(9), 5);
        if (low.startsWith("/bubble ") && text.length() > 8) return applyFontStyle(text.substring(8), 6);
        if (low.startsWith("/wide ") && text.length() > 6) return applyFontStyle(text.substring(6), 7);
        return null;
    }

    public static String applyFontStyle(String s, int style) {
        if (TextUtils.isEmpty(s) || style <= 0) return s;
        StringBuilder sb = new StringBuilder(s.length() * 2);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (style == 1) { // SmallCaps (Latin + basic Cyrillic visual look)
                String src = "abcdefghijklmnopqrstuvwxyz";
                String dst = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";
                int idx = src.indexOf(Character.toLowerCase(c));
                if (idx >= 0) {
                    sb.append(dst.charAt(idx));
                    continue;
                }
            } else if (style == 2) { // Mathematical Bold
                if (c >= 'A' && c <= 'Z') { sb.appendCodePoint(0x1D400 + (c - 'A')); continue; }
                if (c >= 'a' && c <= 'z') { sb.appendCodePoint(0x1D41A + (c - 'a')); continue; }
                if (c >= '0' && c <= '9') { sb.appendCodePoint(0x1D7CE + (c - '0')); continue; }
            } else if (style == 3) { // Mathematical Italic
                if (c >= 'A' && c <= 'Z') { sb.appendCodePoint(0x1D434 + (c - 'A')); continue; }
                if (c >= 'a' && c <= 'z') {
                    sb.appendCodePoint(c == 'h' ? 0x210E : (0x1D44E + (c - 'a')));
                    continue;
                }
            } else if (style == 4) { // Monospace
                if (c >= 'A' && c <= 'Z') { sb.appendCodePoint(0x1D670 + (c - 'A')); continue; }
                if (c >= 'a' && c <= 'z') { sb.appendCodePoint(0x1D68A + (c - 'a')); continue; }
                if (c >= '0' && c <= '9') { sb.appendCodePoint(0x1D7F6 + (c - '0')); continue; }
            } else if (style == 5) { // Fraktur
                if (c >= 'A' && c <= 'Z') {
                    int cp = 0x1D504 + (c - 'A');
                    if (c == 'C') cp = 0x212D;
                    else if (c == 'H') cp = 0x210C;
                    else if (c == 'I') cp = 0x2111;
                    else if (c == 'R') cp = 0x211C;
                    else if (c == 'Z') cp = 0x2128;
                    sb.appendCodePoint(cp);
                    continue;
                }
                if (c >= 'a' && c <= 'z') { sb.appendCodePoint(0x1D51E + (c - 'a')); continue; }
            } else if (style == 6) { // Bubble
                if (c >= 'A' && c <= 'Z') { sb.appendCodePoint(0x24B6 + (c - 'A')); continue; }
                if (c >= 'a' && c <= 'z') { sb.appendCodePoint(0x24D0 + (c - 'a')); continue; }
                if (c >= '1' && c <= '9') { sb.appendCodePoint(0x2460 + (c - '1')); continue; }
                if (c == '0') { sb.append('⓪'); continue; }
            } else if (style == 7) { // Fullwidth Vapor
                if (c >= '!' && c <= '~') { sb.append((char) (c + 0xFEE0)); continue; }
                if (c == ' ') { sb.append('\u3000'); continue; }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public static String rot13(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'a' && c <= 'z') sb.append((char) ('a' + (c - 'a' + 13) % 26));
            else if (c >= 'A' && c <= 'Z') sb.append((char) ('A' + (c - 'A' + 13) % 26));
            else sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Auto-detects Base64 / Hex / Binary / Reversed strings for Message Inspector.
     */
    public static String tryAutoDecode(String raw) {
        if (TextUtils.isEmpty(raw)) return null;
        String s = raw.trim();
        if (s.startsWith("[b64]")) s = s.substring(5).trim();
        if (s.startsWith("[hex]")) {
            s = s.substring(5).trim();
            return decodeHex(s);
        }
        // Binary bytes?
        if (s.matches("([01]{8}\\s*)+")) {
            String[] parts = s.split("\\s+");
            byte[] b = new byte[parts.length];
            for (int i = 0; i < parts.length; i++) b[i] = (byte) Integer.parseInt(parts[i], 2);
            return "Binary → " + new String(b, StandardCharsets.UTF_8);
        }
        // Hex?
        if (s.length() >= 4 && s.length() % 2 == 0 && s.matches("[0-9a-fA-F]+")) {
            String h = decodeHex(s);
            if (h != null) return h;
        }
        // Base64?
        if (s.length() >= 4 && s.matches("[A-Za-z0-9+/=_-]+")) {
            try {
                byte[] dec = Base64.decode(s, s.contains("-") || s.contains("_") ? Base64.URL_SAFE : Base64.DEFAULT);
                String decoded = new String(dec, StandardCharsets.UTF_8);
                if (!decoded.isEmpty() && isMostlyReadable(decoded)) {
                    return "Base64 → " + decoded;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String decodeHex(String s) {
        try {
            byte[] out = new byte[s.length() / 2];
            for (int i = 0; i < out.length; i++) {
                out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
            }
            String txt = new String(out, StandardCharsets.UTF_8);
            if (isMostlyReadable(txt)) return "HEX → " + txt;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isMostlyReadable(String s) {
        int bad = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') bad++;
        }
        return bad == 0;
    }

    // Recursive-descent math expression parser (+ - * / % ^ () sqrt sin cos abs)
    public static double evalMath(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else if (eat('%')) x %= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return +parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    if (!eat(')')) throw new RuntimeException("Missing ')'");
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    if ("pi".equals(func)) {
                        x = Math.PI;
                    } else if ("e".equals(func)) {
                        x = Math.E;
                    } else {
                        x = parseFactor();
                        if ("sqrt".equals(func)) x = Math.sqrt(x);
                        else if ("sin".equals(func)) x = Math.sin(Math.toRadians(x));
                        else if ("cos".equals(func)) x = Math.cos(Math.toRadians(x));
                        else if ("abs".equals(func)) x = Math.abs(x);
                        else throw new RuntimeException("Unknown func: " + func);
                    }
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }
                if (eat('^')) x = Math.pow(x, parseFactor());
                return x;
            }
        }.parse();
    }

    // =========================================================================
    // UI SHEETS & INSTALL DIALOGS (Material You 3)
    // =========================================================================

    public static void openInstallPluginDialog(Context ctx, String rawOrCode, Runnable onInstalled) {
        if (ctx == null || TextUtils.isEmpty(rawOrCode)) return;
        HerDesign.Palette pal = HerDesign.palette();
        PluginEntry preview = importPreviewOnly(rawOrCode);
        if (preview == null) {
            Toast.makeText(ctx, "Некорректный код или JSON плагина", Toast.LENGTH_SHORT).show();
            return;
        }
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 28));
        card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        TextView pill = new TextView(ctx);
        pill.setText("УСТАНОВКА ПЛАГИНА");
        pill.setTextColor(pal.onContainer);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
        pill.setTypeface(AndroidUtilities.bold());
        pill.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
        pill.setBackground(HerDesign.pill(pal.container));
        card.addView(pill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        TextView t = new TextView(ctx);
        t.setText(preview.name);
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19f);
        t.setTypeface(AndroidUtilities.bold());
        card.addView(t);

        TextView meta = new TextView(ctx);
        meta.setText("Автор: " + preview.author + " · Тип: " + preview.category);
        meta.setTextColor(pal.textAccent);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        meta.setTypeface(AndroidUtilities.bold());
        card.addView(meta, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 8));

        TextView desc = new TextView(ctx);
        desc.setText(preview.description);
        desc.setTextColor(pal.inkMuted);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        card.addView(desc, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        if (!TextUtils.isEmpty(preview.trigger)) {
            TextView rule = new TextView(ctx);
            rule.setText("Триггер: " + preview.trigger + "\nОтвет: " + preview.replacement);
            rule.setTextColor(pal.ink);
            rule.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            rule.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
            rule.setBackground(HerDesign.squircle(pal.surfaceAlt, 14));
            card.addView(rule, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));
        }

        LinearLayout btns = new LinearLayout(ctx);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = new TextView(ctx);
        cancel.setText("Отмена");
        cancel.setTextColor(pal.ink);
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        cancel.setTypeface(AndroidUtilities.bold());
        cancel.setGravity(Gravity.CENTER);
        cancel.setBackground(HerDesign.pill(pal.surfaceAlt));
        cancel.setOnClickListener(v -> dialog.dismiss());
        btns.addView(cancel, LayoutHelper.createLinear(0, 44, 1f, 0, 0, 10, 0));

        TextView ok = new TextView(ctx);
        ok.setText("Установить");
        ok.setTextColor(pal.onAccent);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        ok.setTypeface(AndroidUtilities.bold());
        ok.setGravity(Gravity.CENTER);
        ok.setBackground(HerDesign.pill(pal.accent));
        ok.setOnClickListener(v -> {
            dialog.dismiss();
            PluginEntry installed = importPlugin(rawOrCode);
            Toast.makeText(ctx, installed != null ? ("Установлен: " + installed.name) : "Ошибка импорта", Toast.LENGTH_SHORT).show();
            if (installed != null && onInstalled != null) onInstalled.run();
        });
        btns.addView(ok, LayoutHelper.createLinear(0, 44, 1.2f));
        card.addView(btns);

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(324), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    private static PluginEntry importPreviewOnly(String raw) {
        try {
            String clean = raw.trim();
            int pIdx = clean.indexOf(PLUGIN_PREFIX);
            if (pIdx >= 0) {
                String b64 = clean.substring(pIdx + PLUGIN_PREFIX.length()).trim();
                int sp = b64.indexOf(' ');
                if (sp > 0) b64 = b64.substring(0, sp);
                clean = new String(Base64.decode(b64, Base64.URL_SAFE | Base64.NO_WRAP), StandardCharsets.UTF_8);
            }
            JSONObject o = clean.startsWith("[") ? new JSONArray(clean).getJSONObject(0) : new JSONObject(clean);
            return new PluginEntry(
                    o.optString("id", "preview"),
                    o.optString("name", "Плагин"),
                    o.optString("author", "@community"),
                    o.optString("description", "Пользовательский плагин"),
                    o.optString("category", "custom_replace"),
                    false, true,
                    o.optString("trigger", ""),
                    o.optString("replacement", ""),
                    o.optJSONObject("config")
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Quick In-Chat Plugins Launcher Sheet: transforms current input text, inserts macros,
     * switches active font style, or evaluates math in 1 tap.
     */
    public static void showInChatPluginSheet(Context ctx, EditText inputField) {
        if (ctx == null) return;
        ensureLoaded();
        HerDesign.Palette pal = HerDesign.palette();
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 28));
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(16));

        TextView t = new TextView(ctx);
        t.setText("Плагины в чате");
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18.5f);
        t.setTypeface(AndroidUtilities.bold());
        card.addView(t);

        String currentText = inputField != null && inputField.getText() != null ? inputField.getText().toString() : "";
        TextView sub = new TextView(ctx);
        sub.setText(TextUtils.isEmpty(currentText)
                ? "Нажмите на макрос или команду для быстрой вставки в поле ввода"
                : "Текст в поле ввода готов к преобразованию в 1 нажатие");
        sub.setTextColor(pal.inkMuted);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        card.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 12));

        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);

        if (!TextUtils.isEmpty(currentText)) {
            addSheetAction(ctx, list, pal, "Шрифт: ꜱᴍᴀʟʟ ᴄᴀᴘs", applyFontStyle(currentText, 1), () -> {
                setField(inputField, applyFontStyle(currentText, 1));
                dialog.dismiss();
            });
            addSheetAction(ctx, list, pal, "Шрифт: 𝐁𝐨𝐥𝐝", applyFontStyle(currentText, 2), () -> {
                setField(inputField, applyFontStyle(currentText, 2));
                dialog.dismiss();
            });
            addSheetAction(ctx, list, pal, "Шрифт: 𝙼𝚘𝚗𝚘", applyFontStyle(currentText, 4), () -> {
                setField(inputField, applyFontStyle(currentText, 4));
                dialog.dismiss();
            });
            addSheetAction(ctx, list, pal, "Магия: мОкИнг (лесенка)", tryFunCommand("/mock " + currentText), () -> {
                setField(inputField, tryFunCommand("/mock " + currentText));
                dialog.dismiss();
            });
            addSheetAction(ctx, list, pal, "Зашифровать: Base64", tryCipherCommand("/b64 " + currentText), () -> {
                setField(inputField, tryCipherCommand("/b64 " + currentText));
                dialog.dismiss();
            });
            String calc = tryCalcAndRandom("=" + currentText);
            if (calc != null) {
                addSheetAction(ctx, list, pal, "Решить выражение", calc, () -> {
                    setField(inputField, calc);
                    dialog.dismiss();
                });
            }
        }

        // Quick macros & commands
        for (Map.Entry<String, String> m : getMacros().entrySet()) {
            addSheetAction(ctx, list, pal, "Макрос " + m.getKey(), m.getValue(), () -> {
                if (inputField != null) {
                    inputField.append(m.getValue());
                } else {
                    copyText(ctx, m.getValue());
                }
                dialog.dismiss();
            });
        }
        String[][] cmds = {
                {"/calc (25+15)*2", "Калькулятор прямо в сообщении"},
                {"/roll 100", "Случайное число 1..100"},
                {"/coin", "Подбросить монетку (Орёл / Решка)"},
                {"/small текст", "Красивый Unicode-шрифт"},
                {"/b64 секрет", "Зашифровать в Base64"},
        };
        for (String[] c : cmds) {
            addSheetAction(ctx, list, pal, c[0], c[1], () -> {
                if (inputField != null) {
                    inputField.setText(c[0]);
                    inputField.setSelection(c[0].length());
                } else {
                    copyText(ctx, c[0]);
                }
                dialog.dismiss();
            });
        }

        scroll.addView(list);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(300), 0, 0, 0, 12));

        TextView close = new TextView(ctx);
        close.setText("Закрыть");
        close.setTextColor(pal.onAccent);
        close.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        close.setTypeface(AndroidUtilities.bold());
        close.setGravity(Gravity.CENTER);
        close.setBackground(HerDesign.pill(pal.accent));
        close.setOnClickListener(v -> dialog.dismiss());
        card.addView(close, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 42));

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(326), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    private static void addSheetAction(Context ctx, LinearLayout parent, HerDesign.Palette pal,
                                       String title, String sub, Runnable onClick) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(HerDesign.squircle(pal.surfaceAlt, 16));
        row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));

        TextView tv1 = new TextView(ctx);
        tv1.setText(title);
        tv1.setTextColor(pal.ink);
        tv1.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        tv1.setTypeface(AndroidUtilities.bold());
        tv1.setSingleLine(true);
        row.addView(tv1);

        if (!TextUtils.isEmpty(sub)) {
            TextView tv2 = new TextView(ctx);
            tv2.setText(sub);
            tv2.setTextColor(pal.inkMuted);
            tv2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
            tv2.setSingleLine(true);
            tv2.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(tv2);
        }
        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            onClick.run();
        });
        parent.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
    }

    private static void setField(EditText et, String txt) {
        if (et == null || txt == null) return;
        et.setText(txt);
        et.setSelection(txt.length());
        HerFocusTracker.recordPluginTrigger();
    }

    private static void copyText(Context ctx, String txt) {
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("HerGram Plugin", txt));
            Toast.makeText(ctx, "Скопировано: " + txt, Toast.LENGTH_SHORT).show();
        }
    }
}
