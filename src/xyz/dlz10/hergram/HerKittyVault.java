/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.LayoutHelper;

import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HerMax 4-Kitty Mascot Easter Eggs & built-in procedural soft-purr DSP synthesizer.
 * Uses only original user-supplied HerMax kitty artwork in assets/hergram_cats/.
 */
public final class HerKittyVault {

    public static final class KittyCard {
        public final String assetName;
        public final String titleRu;
        public final String bioRu;
        public final String tagRu;

        KittyCard(String assetName, String titleRu, String bioRu, String tagRu) {
            this.assetName = assetName;
            this.titleRu = titleRu;
            this.bioRu = bioRu;
            this.tagRu = tagRu;
        }
    }

    public static final KittyCard[] CARDS = {
            new KittyCard("hergram_cats/kitty_h_dark.webp", "Хранитель HerGram",
                    "Главный талисман HerGram от @HerDlz. Мурчит при каждом нажатии и присматривает за облаком бейджей.", "#HerGram"),
            new KittyCard("hergram_cats/kitty_h_lavender.webp", "Лавандовый Мур",
                    "Отвечает за фиолетовый стиль Material You 3 и мягкие скругления во всех окнах.", "#HerMax"),
            new KittyCard("hergram_cats/kitty_send_purple.webp", "Котик-Почтальон",
                    "Доставляет сообщения без лишних трекеров в ссылках и зовёт всех в канал @HerDlz10.", "#HerDlz10"),
            new KittyCard("hergram_cats/kitty_music_purple.webp", "Диджей Пушок",
                    "Заведует музыкальной вкладкой, текстами песен и уютным настроением в профиле.", "#Music")
    };

    private static final ConcurrentHashMap<String, Bitmap> CACHE = new ConcurrentHashMap<>();
    private static int chatTabTaps;
    private static long lastTapMs;

    private HerKittyVault() {
    }

    public static void onChatsTabTapped(Activity activity) {
        long now = System.currentTimeMillis();
        if (now - lastTapMs > 900L) {
            chatTabTaps = 1;
        } else {
            chatTabTaps++;
        }
        lastTapMs = now;
        if (chatTabTaps >= 7) {
            chatTabTaps = 0;
            openShowcase(activity, 0);
        }
    }

    public static Bitmap loadBitmapSync(String assetPath) {
        Bitmap cached = CACHE.get(assetPath);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        try (InputStream in = ApplicationLoader.applicationContext.getAssets().open(assetPath)) {
            Bitmap bmp = BitmapFactory.decodeStream(in);
            if (bmp != null) {
                CACHE.put(assetPath, bmp);
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void loadAsync(String assetPath, ImageView target) {
        Bitmap cached = CACHE.get(assetPath);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bmp = loadBitmapSync(assetPath);
            if (bmp != null) {
                AndroidUtilities.runOnUIThread(() -> target.setImageBitmap(bmp));
            }
        });
    }

    /**
     * Synthesizes a clean soft meow/purr chime using native Android AudioTrack (zero external audio files).
     */
    public static void playSoftPurr() {
        Utilities.globalQueue.postRunnable(() -> {
            try {
                final int sr = 22050;
                final int count = sr * 45 / 100; // 0.45 sec
                short[] pcm = new short[count];
                double phase = 0.0;
                for (int i = 0; i < count; i++) {
                    double t = (double) i / count;
                    double freq = 420.0 + 230.0 * Math.sin(Math.PI * Math.pow(t, 0.75)) - 90.0 * t * t;
                    freq *= 1.0 + 0.04 * Math.sin(2.0 * Math.PI * 18.0 * (i / (double) sr));
                    phase += (2.0 * Math.PI * freq) / sr;
                    double env = Math.min(1.0, Math.min(t * 10.0, (1.0 - t) * 4.5));
                    double sample = (Math.sin(phase) * 0.72 + Math.sin(phase * 2.0) * 0.20) * env;
                    pcm[i] = (short) (sample * 11000.0);
                }
                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sr)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(pcm.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep(520L);
                track.release();
            } catch (Throwable ignored) {
            }
        });
    }

    public static void openShowcase(Activity activity, int initialIndex) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            HerDesign.Palette pal = HerDesign.palette();
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            final int[] idx = {Math.abs(initialIndex) % CARDS.length};
            final int[] pats = {0};

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setGravity(Gravity.CENTER_HORIZONTAL);
            root.setBackground(HerDesign.squircle(pal.surface, 28));
            root.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

            TextView badgePill = new TextView(activity);
            badgePill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            badgePill.setTypeface(AndroidUtilities.bold());
            badgePill.setTextColor(pal.onAccent);
            badgePill.setBackground(HerDesign.pill(pal.accent));
            badgePill.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(4), AndroidUtilities.dp(12), AndroidUtilities.dp(4));
            root.addView(badgePill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

            ImageView pic = new ImageView(activity);
            pic.setScaleType(ImageView.ScaleType.FIT_CENTER);
            pic.setBackground(HerDesign.squircle(pal.surfaceAlt, 22));
            pic.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8));
            root.addView(pic, LayoutHelper.createLinear(210, 210, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 14));

            TextView title = new TextView(activity);
            title.setTextColor(pal.ink);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
            title.setTypeface(AndroidUtilities.bold());
            title.setGravity(Gravity.CENTER);
            root.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            TextView bio = new TextView(activity);
            bio.setTextColor(pal.inkMuted);
            bio.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            bio.setGravity(Gravity.CENTER);
            bio.setLineSpacing(AndroidUtilities.dp(2.5f), 1f);
            root.addView(bio, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

            Runnable render = () -> {
                KittyCard card = CARDS[idx[0]];
                badgePill.setText(card.tagRu + " · " + (idx[0] + 1) + "/" + CARDS.length + (pats[0] > 0 ? " · ♥ " + pats[0] : ""));
                title.setText(card.titleRu);
                bio.setText(card.bioRu);
                loadAsync(card.assetName, pic);
            };
            render.run();

            pic.setOnClickListener(v -> {
                pats[0]++;
                playSoftPurr();
                pic.animate().scaleX(1.09f).scaleY(0.92f).setDuration(110).withEndAction(() ->
                        pic.animate().scaleX(1f).scaleY(1f).setDuration(240).setInterpolator(new OvershootInterpolator(1.8f)).start()
                ).start();
                render.run();
            });

            LinearLayout controls = new LinearLayout(activity);
            controls.setOrientation(LinearLayout.HORIZONTAL);
            controls.setGravity(Gravity.CENTER);

            TextView nextBtn = new TextView(activity);
            nextBtn.setText("Следующий котик →");
            nextBtn.setTextColor(pal.ink);
            nextBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            nextBtn.setTypeface(AndroidUtilities.bold());
            nextBtn.setGravity(Gravity.CENTER);
            nextBtn.setBackground(HerDesign.pill(pal.surfaceAlt));
            nextBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
            nextBtn.setOnClickListener(v -> {
                idx[0] = (idx[0] + 1) % CARDS.length;
                playSoftPurr();
                render.run();
            });
            controls.addView(nextBtn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

            TextView tgBtn = new TextView(activity);
            tgBtn.setText("@HerDlz10");
            tgBtn.setTextColor(pal.onAccent);
            tgBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            tgBtn.setTypeface(AndroidUtilities.bold());
            tgBtn.setGravity(Gravity.CENTER);
            tgBtn.setBackground(HerDesign.pill(pal.accent));
            tgBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
            tgBtn.setOnClickListener(v -> {
                dialog.dismiss();
                Browser.openUrl(activity, HerBrand.CHANNEL_URL);
            });
            controls.addView(tgBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
            root.addView(controls, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            dialog.setContentView(root, new ViewGroup.LayoutParams(AndroidUtilities.dp(324), ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.show();
            playSoftPurr();
        } catch (Throwable ignored) {
        }
    }
}
