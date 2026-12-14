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
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.transition.TransitionManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AyuGram Edit History Vault with animated transitions, word-level diff highlighting,
 * and one-tap copy.
 */
public final class HerEditHistory {

    public static final class Revision {
        public final String text;
        public final long atMs;

        Revision(String text, long atMs) {
            this.text = text;
            this.atMs = atMs;
        }
    }

    private static final String FILE = "hergram_edit_history.json";
    private static final ConcurrentHashMap<String, List<Revision>> HISTORY = new ConcurrentHashMap<>();
    private static volatile boolean loaded;

    private HerEditHistory() {
    }

    private static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try {
            File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
            if (!f.exists()) return;
            byte[] buf = new byte[(int) f.length()];
            try (FileInputStream in = new FileInputStream(f)) {
                int n = in.read(buf);
                if (n > 0) {
                    JSONObject root = new JSONObject(new String(buf, 0, n, StandardCharsets.UTF_8));
                    java.util.Iterator<String> keys = root.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        JSONArray arr = root.optJSONArray(k);
                        if (arr == null) continue;
                        List<Revision> revs = new ArrayList<>();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o != null) revs.add(new Revision(o.optString("t", ""), o.optLong("d", 0)));
                        }
                        if (!revs.isEmpty()) HISTORY.put(k, revs);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void captureBeforeEdit(int account, long dialogId, int msgId, String previousText) {
        if (!HerPrefs.editHistory() || msgId <= 0 || TextUtils.isEmpty(previousText)) return;
        ensureLoaded();
        String k = account + ":" + dialogId + ":" + msgId;
        List<Revision> list = HISTORY.computeIfAbsent(k, x -> new ArrayList<>());
        synchronized (list) {
            if (!list.isEmpty() && previousText.equals(list.get(list.size() - 1).text)) {
                return;
            }
            list.add(new Revision(previousText, System.currentTimeMillis()));
            if (list.size() > 30) list.remove(0);
        }
        saveAsync();
    }

    public static List<Revision> get(int account, long dialogId, int msgId) {
        ensureLoaded();
        List<Revision> list = HISTORY.get(account + ":" + dialogId + ":" + msgId);
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    public static int count(MessageObject obj) {
        if (obj == null) return 0;
        ensureLoaded();
        List<Revision> list = HISTORY.get(obj.currentAccount + ":" + obj.getDialogId() + ":" + obj.getId());
        return list != null ? list.size() : 0;
    }

    public static boolean hasHistory(MessageObject obj) {
        return count(obj) > 0;
    }

    public static void showSheet(Context context, MessageObject obj) {
        if (context == null || obj == null) return;
        List<Revision> revs = get(obj.currentAccount, obj.getDialogId(), obj.getId());
        HerDesign.Palette pal = HerDesign.palette();
        String currentText = obj.messageOwner != null && obj.messageOwner.message != null
                ? obj.messageOwner.message : "";

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 26));
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(18), AndroidUtilities.dp(16));

        LinearLayout headRow = new LinearLayout(context);
        headRow.setOrientation(LinearLayout.HORIZONTAL);
        headRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView head = new TextView(context);
        head.setText("История изменений (" + revs.size() + ")");
        head.setTextColor(pal.ink);
        head.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        head.setTypeface(AndroidUtilities.bold());
        headRow.addView(head, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        final boolean[] diffMode = {true};
        TextView diffToggle = new TextView(context);
        diffToggle.setText("Diff: ВКЛ");
        diffToggle.setTextColor(pal.onAccent);
        diffToggle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        diffToggle.setTypeface(AndroidUtilities.bold());
        diffToggle.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        diffToggle.setBackground(HerDesign.pill(pal.accent));
        headRow.addView(diffToggle);

        card.addView(headRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        ScrollView scroll = new ScrollView(context);
        LinearLayout listCol = new LinearLayout(context);
        listCol.setOrientation(LinearLayout.VERTICAL);

        Runnable renderList = new Runnable() {
            @Override
            public void run() {
                if (Build.VERSION.SDK_INT >= 19) {
                    TransitionManager.beginDelayedTransition(listCol);
                }
                listCol.removeAllViews();
                SimpleDateFormat fmt = new SimpleDateFormat("dd MMM HH:mm:ss", Locale.getDefault());

                // Current active version card
                LinearLayout curRow = new LinearLayout(context);
                curRow.setOrientation(LinearLayout.VERTICAL);
                curRow.setBackground(HerDesign.outlineSquircle(pal.surfaceAlt, pal.accentDim, 1.2f, 16));
                curRow.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));

                TextView curTag = new TextView(context);
                curTag.setText("Сейчас (актуально)");
                curTag.setTextColor(pal.textAccent);
                curTag.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                curTag.setTypeface(AndroidUtilities.bold());
                curRow.addView(curTag);

                TextView curBody = new TextView(context);
                curBody.setText(currentText);
                curBody.setTextColor(pal.ink);
                curBody.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                curRow.addView(curBody, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));
                listCol.addView(curRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

                // Show revisions newest-first for quick inspection
                for (int i = revs.size() - 1; i >= 0; i--) {
                    final int revNum = i + 1;
                    Revision rev = revs.get(i);
                    String nextVer = (i == revs.size() - 1) ? currentText : revs.get(i + 1).text;

                    LinearLayout row = new LinearLayout(context);
                    row.setOrientation(LinearLayout.VERTICAL);
                    row.setBackground(HerDesign.squircle(pal.surfaceAlt, 14));
                    row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));

                    LinearLayout metaRow = new LinearLayout(context);
                    metaRow.setOrientation(LinearLayout.HORIZONTAL);
                    metaRow.setGravity(Gravity.CENTER_VERTICAL);

                    TextView ts = new TextView(context);
                    ts.setText("Версия #" + revNum + " · " + fmt.format(new Date(rev.atMs)));
                    ts.setTextColor(pal.textAccent);
                    ts.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                    ts.setTypeface(AndroidUtilities.bold());
                    metaRow.addView(ts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

                    TextView copyBtn = new TextView(context);
                    copyBtn.setText("Копировать");
                    copyBtn.setTextColor(pal.inkMuted);
                    copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                    copyBtn.setTypeface(AndroidUtilities.bold());
                    copyBtn.setOnClickListener(v -> {
                        try {
                            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("HerGram Edit", rev.text));
                                Toast.makeText(context, "Текст версии #" + revNum + " скопирован", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable ignored) {
                        }
                    });
                    metaRow.addView(copyBtn);
                    row.addView(metaRow);

                    TextView body = new TextView(context);
                    body.setText(diffMode[0] ? buildWordDiff(rev.text, nextVer, pal) : rev.text);
                    body.setTextColor(pal.ink);
                    body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    row.addView(body, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 5, 0, 0));

                    listCol.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
                }
            }
        };

        renderList.run();
        diffToggle.setOnClickListener(v -> {
            diffMode[0] = !diffMode[0];
            diffToggle.setText(diffMode[0] ? "Diff: ВКЛ" : "Diff: ВЫКЛ");
            diffToggle.setBackground(HerDesign.pill(diffMode[0] ? pal.accent : pal.surfaceAlt));
            diffToggle.setTextColor(diffMode[0] ? pal.onAccent : pal.ink);
            renderList.run();
        });

        scroll.addView(listCol);
        card.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(320), 0, 0, 0, 10));

        TextView close = new TextView(context);
        close.setText("Закрыть");
        close.setTextColor(pal.onAccent);
        close.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        close.setTypeface(AndroidUtilities.bold());
        close.setGravity(Gravity.CENTER);
        close.setBackground(HerDesign.pill(pal.accent));
        close.setOnClickListener(v -> dialog.dismiss());
        card.addView(close, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 40));

        card.setAlpha(0f);
        card.setScaleX(0.93f);
        card.setScaleY(0.93f);
        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(324), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(new OvershootInterpolator(1.05f)).start();
    }

    /** Builds clean inline word diff between oldRev and nextRev (LCS matching). */
    private static CharSequence buildWordDiff(String oldStr, String nextStr, HerDesign.Palette pal) {
        if (oldStr == null) oldStr = "";
        if (nextStr == null) nextStr = "";
        String[] a = oldStr.split("\\s+");
        String[] b = nextStr.split("\\s+");
        if (a.length > 140 || b.length > 140) {
            return oldStr;
        }
        int n = a.length, m = b.length;
        int[][] dp = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                dp[i][j] = a[i].equals(b[j])
                        ? 1 + dp[i + 1][j + 1]
                        : Math.max(dp[i + 1][j], dp[i][j + 1]);
            }
        }
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int delColor = pal.dark ? 0xFFFF8A9B : 0xFFC8324B;
        int delBg = pal.dark ? 0x33FF5A70 : 0x22E11D48;
        int addColor = pal.dark ? 0xFFA5F3C4 : 0xFF0E7C48;
        int addBg = pal.dark ? 0x3022C55E : 0x2216A34A;

        int i = 0, j = 0;
        while (i < n && j < m) {
            if (a[i].equals(b[j])) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(a[i]);
                i++;
                j++;
            } else if (dp[i + 1][j] >= dp[i][j + 1]) {
                appendStyledWord(sb, a[i], delColor, delBg, true);
                i++;
            } else {
                appendStyledWord(sb, b[j], addColor, addBg, false);
                j++;
            }
        }
        while (i < n) {
            appendStyledWord(sb, a[i], delColor, delBg, true);
            i++;
        }
        while (j < m) {
            appendStyledWord(sb, b[j], addColor, addBg, false);
            j++;
        }
        return sb;
    }

    private static void appendStyledWord(SpannableStringBuilder sb, String w, int fg, int bg, boolean strike) {
        if (TextUtils.isEmpty(w)) return;
        if (sb.length() > 0) sb.append(" ");
        int start = sb.length();
        sb.append(w);
        int end = sb.length();
        sb.setSpan(new ForegroundColorSpan(fg), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new BackgroundColorSpan(bg), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (strike) {
            sb.setSpan(new StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private static void saveAsync() {
        Utilities.globalQueue.postRunnable(() -> {
            try {
                JSONObject root = new JSONObject();
                for (String k : HISTORY.keySet()) {
                    List<Revision> revs = HISTORY.get(k);
                    if (revs == null) continue;
                    JSONArray arr = new JSONArray();
                    synchronized (revs) {
                        for (Revision r : revs) {
                            JSONObject o = new JSONObject();
                            o.put("t", r.text);
                            o.put("d", r.atMs);
                            arr.put(o);
                        }
                    }
                    root.put(k, arr);
                }
                File f = new File(ApplicationLoader.applicationContext.getFilesDir(), FILE);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(root.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (Throwable ignored) {
            }
        });
    }
}
