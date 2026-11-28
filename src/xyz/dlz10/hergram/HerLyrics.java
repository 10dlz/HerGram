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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Components.LayoutHelper;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * LRCLIB music lyrics fetcher + Material 3 lyrics sheet with HerMax DJ kitty header.
 */
public final class HerLyrics {

    public interface Callback {
        void onLyrics(String text);
    }

    private HerLyrics() {
    }

    public static void fetch(String artist, String title, Callback cb) {
        Utilities.globalQueue.postRunnable(() -> {
            String result = null;
            try {
                String q = URLEncoder.encode((artist == null ? "" : artist + " ") + (title == null ? "" : title), "UTF-8");
                HttpURLConnection conn = (HttpURLConnection) new URL("https://lrclib.net/api/search?q=" + q).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(10_000);
                conn.setRequestProperty("User-Agent", "HerGram/" + HerBrand.APP_VERSION + " (" + HerBrand.CHANNEL_URL + ")");
                if (conn.getResponseCode() == 200) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    try (InputStream in = conn.getInputStream()) {
                        while ((n = in.read(buf)) >= 0) bos.write(buf, 0, n);
                    }
                    JSONArray arr = new JSONArray(bos.toString("UTF-8"));
                    if (arr.length() > 0) {
                        JSONObject item = arr.optJSONObject(0);
                        if (item != null) {
                            String plain = item.optString("plainLyrics", "");
                            String synced = item.optString("syncedLyrics", "");
                            result = !TextUtils.isEmpty(plain) ? plain : synced.replaceAll("\\[\\d{2}:\\d{2}\\.\\d{2,3}\\]\\s*", "");
                        }
                    }
                }
                conn.disconnect();
            } catch (Throwable ignored) {
            }
            String finalText = result;
            if (cb != null) AndroidUtilities.runOnUIThread(() -> cb.onLyrics(finalText));
        });
    }

    public static void showLyricsSheet(Context context, String artist, String title) {
        if (context == null) return;
        HerDesign.Palette pal = HerDesign.palette();

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 26));
        card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(18), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView djCat = new ImageView(context);
        HerKittyVault.loadAsync(HerKittyVault.CARDS[3].assetName, djCat);
        header.addView(djCat, LayoutHelper.createLinear(44, 44, 0, 0, 12, 0));

        TextView headTitle = new TextView(context);
        headTitle.setText((TextUtils.isEmpty(artist) ? "Трек" : artist) + " — " + (TextUtils.isEmpty(title) ? "Без названия" : title));
        headTitle.setTextColor(pal.ink);
        headTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        headTitle.setTypeface(AndroidUtilities.bold());
        header.addView(headTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        card.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        ScrollView scroll = new ScrollView(context);
        TextView lyricsView = new TextView(context);
        lyricsView.setText("Ищу текст песни...");
        lyricsView.setTextColor(pal.inkMuted);
        lyricsView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        lyricsView.setLineSpacing(AndroidUtilities.dp(3), 1f);
        scroll.addView(lyricsView);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(320)));

        fetch(artist, title, txt -> {
            lyricsView.setText(TextUtils.isEmpty(txt) ? "Текст для этого трека не найден." : txt);
            lyricsView.setTextColor(TextUtils.isEmpty(txt) ? pal.inkMuted : pal.ink);
        });

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(320), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }
}
