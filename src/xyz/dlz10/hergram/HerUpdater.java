/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.LayoutHelper;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Checks Firebase RTDB /hergram/version.json for new releases by @dlz10
 * and presents a Material You 3 changelog dialog.
 */
public final class HerUpdater {

    public interface OnResult {
        void onChecked(ReleaseInfo info);
    }

    public static final class ReleaseInfo {
        public final String version;
        public final String about;
        public final String apkUrl;
        public final boolean newer;
        public final List<String> changelog;

        ReleaseInfo(String version, String about, String apkUrl, boolean newer, List<String> changelog) {
            this.version = version;
            this.about = about;
            this.apkUrl = apkUrl;
            this.newer = newer;
            this.changelog = changelog != null ? changelog : Collections.emptyList();
        }
    }

    private HerUpdater() {
    }

    public static void checkNow(OnResult callback) {
        Utilities.globalQueue.postRunnable(() -> {
            ReleaseInfo info = null;
            try {
                String raw = fetchUrl(HerBrand.VERSION_ENDPOINT);
                JSONObject o = null;
                if (!TextUtils.isEmpty(raw) && !"null".equals(raw)) {
                    o = new JSONObject(raw);
                } else {
                    String proxyRaw = fetchUrl(HerBrand.PROXY_BADGES_ENDPOINT + "?action=version");
                    if (!TextUtils.isEmpty(proxyRaw)) {
                        JSONObject wrap = new JSONObject(proxyRaw);
                        if (wrap.optBoolean("ok", false)) {
                            o = wrap.optJSONObject("version");
                        }
                    }
                }
                if (o != null) {
                    String ver = o.optString("version", HerBrand.APP_VERSION);
                    String lang = "";
                    try {
                        lang = LocaleController.getInstance().getCurrentLocale().getLanguage();
                    } catch (Throwable ignored) {
                    }
                    String about = "ru".equalsIgnoreCase(lang) && o.has("about_ru")
                            ? o.optString("about_ru")
                            : o.optString("about", "");
                    String apk = o.optString("apk", HerBrand.CHANNEL_URL);
                    List<String> changelog = parseChangelog(o, lang);
                    info = new ReleaseInfo(ver, about, apk, compareVersions(ver, HerBrand.APP_VERSION) > 0, changelog);
                }
            } catch (Throwable ignored) {
            }
            ReleaseInfo finalInfo = info;
            if (callback != null) {
                AndroidUtilities.runOnUIThread(() -> callback.onChecked(finalInfo));
            }
        });
    }

    private static List<String> parseChangelog(JSONObject o, String lang) {
        ArrayList<String> list = new ArrayList<>();
        JSONArray arr = null;
        if ("ru".equalsIgnoreCase(lang) && o.has("changelog_ru")) {
            arr = o.optJSONArray("changelog_ru");
        }
        if (arr == null && o.has("changelog")) {
            arr = o.optJSONArray("changelog");
        }
        if (arr == null && o.has("changelog_ru")) {
            arr = o.optJSONArray("changelog_ru");
        }
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String line = arr.optString(i, "").trim();
                if (!line.isEmpty()) {
                    list.add(line);
                }
            }
        }
        return list;
    }

    public static void showUpdateDialog(Context context, ReleaseInfo info) {
        if (context == null || info == null) return;
        try {
            HerDesign.Palette pal = HerDesign.palette();
            Dialog dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(HerDesign.squircle(pal.surface, 26));
            card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(16));

            TextView badge = new TextView(context);
            badge.setText(info.newer ? ("НОВОЕ ОБНОВЛЕНИЕ · v" + info.version) : ("АКТУАЛЬНАЯ СБОРКА · v" + HerBrand.APP_VERSION));
            badge.setTextColor(pal.onAccent);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
            badge.setTypeface(AndroidUtilities.bold());
            badge.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
            badge.setBackground(HerDesign.pill(info.newer ? pal.accent : pal.accentDim));
            card.addView(badge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

            TextView title = new TextView(context);
            title.setText(info.newer ? ("Что нового в HerGram " + info.version) : ("HerGram " + info.version));
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18.5f);
            title.setTypeface(AndroidUtilities.bold());
            card.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            if (!TextUtils.isEmpty(info.about)) {
                TextView aboutView = new TextView(context);
                aboutView.setText(info.about);
                aboutView.setTextColor(pal.inkMuted);
                aboutView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                card.addView(aboutView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
            }

            if (!info.changelog.isEmpty()) {
                ScrollView scroll = new ScrollView(context);
                LinearLayout col = new LinearLayout(context);
                col.setOrientation(LinearLayout.VERTICAL);
                for (String item : info.changelog) {
                    TextView row = new TextView(context);
                    row.setText("• " + item);
                    row.setTextColor(pal.ink);
                    row.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
                    row.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));
                    row.setBackground(HerDesign.squircle(pal.surfaceAlt, 12));
                    col.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));
                }
                scroll.addView(col);
                card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT,
                        Math.min(AndroidUtilities.dp(240), AndroidUtilities.dp(46 * info.changelog.size() + 8)),
                        0, 0, 0, 12));
            }

            LinearLayout btnRow = new LinearLayout(context);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);

            TextView closeBtn = new TextView(context);
            closeBtn.setText("Закрыть");
            closeBtn.setTextColor(pal.ink);
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
            closeBtn.setTypeface(AndroidUtilities.bold());
            closeBtn.setGravity(Gravity.CENTER);
            closeBtn.setBackground(HerDesign.pill(pal.surfaceAlt));
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            btnRow.addView(closeBtn, LayoutHelper.createLinear(0, 42, 1f, 0, 0, 8, 0));

            TextView actionBtn = new TextView(context);
            actionBtn.setText(info.newer ? "Скачать APK" : "Канал @HerGramMod");
            actionBtn.setTextColor(pal.onAccent);
            actionBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
            actionBtn.setTypeface(AndroidUtilities.bold());
            actionBtn.setGravity(Gravity.CENTER);
            actionBtn.setBackground(HerDesign.pill(pal.accent));
            actionBtn.setOnClickListener(v -> {
                dialog.dismiss();
                Browser.openUrl(context, info.newer ? info.apkUrl : "https://t.me/HerGramMod");
            });
            btnRow.addView(actionBtn, LayoutHelper.createLinear(0, 42, 1.35f));

            card.addView(btnRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(326), ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.show();
        } catch (Throwable ignored) {
            if (info.newer && !TextUtils.isEmpty(info.apkUrl)) {
                Browser.openUrl(context, info.apkUrl);
            }
        }
    }

    private static String fetchUrl(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10_000);
            conn.setRequestProperty("User-Agent", "HerGram/" + HerBrand.APP_VERSION);
            if (conn.getResponseCode() != 200) {
                return null;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int n;
            try (InputStream in = conn.getInputStream()) {
                while ((n = in.read(buf)) >= 0) bos.write(buf, 0, n);
            }
            return bos.toString("UTF-8").trim();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.replaceAll("[^0-9.]", "").split("\\.");
        String[] pb = b.replaceAll("[^0-9.]", "").split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length && !pa[i].isEmpty() ? Integer.parseInt(pa[i]) : 0;
            int vb = i < pb.length && !pb[i].isEmpty() ? Integer.parseInt(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }
}
