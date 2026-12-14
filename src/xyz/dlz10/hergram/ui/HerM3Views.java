/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;

import xyz.dlz10.hergram.HerDesign;

/**
 * Clean Material You 3 Expressive UI primitives (zero emojis, zero bottom plaques,
 * spring-animated switches/sliders/segments/hue spectrum, and tonal M3 dialogs).
 */
public final class HerM3Views {

    private HerM3Views() {
    }

    public interface OnTextSubmit {
        void onSubmit(String text);
    }

    public interface OnIntChange {
        void onChanged(int value);
    }

    public interface OnBoolChange {
        void onChanged(boolean checked);
    }

    /**
     * Base fragment with an Expressive M3 Top App Bar (no bottom plaque/bar)
     * and dynamic tonal surface container background.
     */
    public abstract static class BaseM3Fragment extends BaseFragment {

        protected FrameLayout rootFrame;
        protected ScrollView scrollView;
        protected LinearLayout contentCol;
        protected TextView headerTitle;
        protected TextView headerSub;
        protected View headerBar;
        protected int savedScrollY;

        protected abstract String getM3Title();

        protected String getM3Subtitle() {
            return null;
        }

        protected abstract void buildM3Content(Context ctx, LinearLayout container);

        @Override
        public View createView(Context context) {
            if (actionBar != null) {
                actionBar.setAddToContainer(false);
            }
            if (scrollView != null) {
                savedScrollY = scrollView.getScrollY();
            }
            rootFrame = new FrameLayout(context);
            rebuildScreen();
            fragmentView = rootFrame;
            return fragmentView;
        }

        protected void rebuildScreen() {
            if (rootFrame == null) return;
            Context ctx = rootFrame.getContext();
            if (scrollView != null) {
                savedScrollY = scrollView.getScrollY();
            }
            int prevScrollY = savedScrollY;
            rootFrame.removeAllViews();

            HerDesign.Palette pal = HerDesign.palette();
            rootFrame.setBackgroundColor(pal.bg);

            LinearLayout page = new LinearLayout(ctx);
            page.setOrientation(LinearLayout.VERTICAL);

            headerBar = buildTopBar(ctx, pal);
            page.addView(headerBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            scrollView = new ScrollView(ctx);
            scrollView.setVerticalScrollBarEnabled(false);
            scrollView.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
            scrollView.setClipToPadding(false);
            scrollView.getViewTreeObserver().addOnScrollChangedListener(() -> {
                if (scrollView != null) {
                    savedScrollY = scrollView.getScrollY();
                }
            });

            contentCol = new LinearLayout(ctx);
            contentCol.setOrientation(LinearLayout.VERTICAL);
            contentCol.setClipChildren(false);
            contentCol.setClipToPadding(false);
            contentCol.setPadding(
                    AndroidUtilities.dp(16),
                    AndroidUtilities.dp(6),
                    AndroidUtilities.dp(16),
                    AndroidUtilities.dp(36) + AndroidUtilities.navigationBarHeight
            );
            buildM3Content(ctx, contentCol);
            scrollView.addView(contentCol, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            page.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));
            rootFrame.addView(page, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

            if (prevScrollY > 0) {
                final ScrollView sv = scrollView;
                sv.post(() -> sv.scrollTo(0, prevScrollY));
            }
        }

        private View buildTopBar(Context ctx, HerDesign.Palette pal) {
            LinearLayout bar = new LinearLayout(ctx);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(
                    AndroidUtilities.dp(16),
                    AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12),
                    AndroidUtilities.dp(16),
                    AndroidUtilities.dp(12)
            );

            FrameLayout backBtn = new FrameLayout(ctx);
            backBtn.setBackground(HerDesign.squircle(pal.surface, 16));
            ImageView backIv = new ImageView(ctx);
            backIv.setImageResource(R.drawable.hergram_ic_arrow_back);
            backIv.setColorFilter(new PorterDuffColorFilter(pal.ink, PorterDuff.Mode.SRC_IN));
            backIv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            backBtn.addView(backIv, LayoutHelper.createFrame(22, 22, Gravity.CENTER));
            backBtn.setOnClickListener(v -> {
                animateBounce(v);
                finishFragment();
            });
            bar.addView(backBtn, LayoutHelper.createLinear(42, 42, 0, 0, 14, 0));

            LinearLayout titleCol = new LinearLayout(ctx);
            titleCol.setOrientation(LinearLayout.VERTICAL);

            headerTitle = new TextView(ctx);
            headerTitle.setText(getM3Title());
            headerTitle.setTextColor(pal.ink);
            headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22f);
            headerTitle.setTypeface(AndroidUtilities.bold());
            headerTitle.setSingleLine(true);
            headerTitle.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(headerTitle);

            String sub = getM3Subtitle();
            if (!TextUtils.isEmpty(sub)) {
                headerSub = new TextView(ctx);
                headerSub.setText(sub);
                headerSub.setTextColor(pal.inkMuted);
                headerSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
                headerSub.setSingleLine(true);
                headerSub.setEllipsize(TextUtils.TruncateAt.END);
                titleCol.addView(headerSub);
            }
            bar.addView(titleCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
            return bar;
        }

        @Override
        public boolean isLightStatusBar() {
            return !HerDesign.palette().dark;
        }
    }

    public static TextView footerHint(Context ctx, String text) {
        HerDesign.Palette pal = HerDesign.palette();
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(pal.inkMuted);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        tv.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
        return tv;
    }

    public static void animateBounce(View v) {
        if (v == null) return;
        v.animate().cancel();
        v.setScaleX(0.95f);
        v.setScaleY(0.95f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(240)
                .setInterpolator(new OvershootInterpolator(1.8f)).start();
    }

    public static TextView sectionLabel(Context ctx, String text) {
        HerDesign.Palette pal = HerDesign.palette();
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(pal.textAccent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(14), AndroidUtilities.dp(8), AndroidUtilities.dp(8));
        return tv;
    }

    public static LinearLayout card(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 26));
        card.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(8), AndroidUtilities.dp(14), AndroidUtilities.dp(8));
        return card;
    }

    public static View divider(Context ctx) {
        HerDesign.Palette pal = HerDesign.palette();
        View d = new View(ctx);
        d.setBackgroundColor(ColorUtils.setAlphaComponent(pal.outline, pal.dark ? 62 : 90));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, AndroidUtilities.dp(0.8f)));
        lp.leftMargin = AndroidUtilities.dp(52);
        lp.rightMargin = AndroidUtilities.dp(4);
        d.setLayoutParams(lp);
        return d;
    }

    public static View navRow(Context ctx, @DrawableRes int iconRes, String title, String subtitle, String badgePill, Runnable onClick) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(11), AndroidUtilities.dp(4), AndroidUtilities.dp(11));

        if (iconRes != 0) {
            FrameLayout icBox = new FrameLayout(ctx);
            icBox.setBackground(HerDesign.squircle(pal.container, 14));
            ImageView iv = new ImageView(ctx);
            iv.setImageResource(iconRes);
            iv.setColorFilter(new PorterDuffColorFilter(pal.onContainer, PorterDuff.Mode.SRC_IN));
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            icBox.addView(iv, LayoutHelper.createFrame(21, 21, Gravity.CENTER));
            row.addView(icBox, LayoutHelper.createLinear(40, 40, 0, 0, 14, 0));
        }

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvT = new TextView(ctx);
        tvT.setText(title);
        tvT.setTextColor(pal.ink);
        tvT.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        tvT.setTypeface(AndroidUtilities.bold());
        textCol.addView(tvT);

        if (!TextUtils.isEmpty(subtitle)) {
            TextView tvS = new TextView(ctx);
            tvS.setText(subtitle);
            tvS.setTextColor(pal.inkMuted);
            tvS.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            textCol.addView(tvS, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        }
        row.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        if (!TextUtils.isEmpty(badgePill)) {
            TextView pill = new TextView(ctx);
            pill.setText(badgePill);
            pill.setTextColor(pal.onContainer);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
            pill.setTypeface(AndroidUtilities.bold());
            pill.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
            pill.setBackground(HerDesign.pill(pal.surfaceAlt));
            row.addView(pill);
        }

        if (onClick != null) {
            row.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                animateBounce(v);
                onClick.run();
            });
        }
        return row;
    }

    public static View switchRow(Context ctx, @DrawableRes int iconRes, String title, String subtitle, boolean initial, OnBoolChange onChange) {
        HerDesign.Palette pal = HerDesign.palette();
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(11), AndroidUtilities.dp(4), AndroidUtilities.dp(11));

        if (iconRes != 0) {
            FrameLayout icBox = new FrameLayout(ctx);
            icBox.setBackground(HerDesign.squircle(pal.container, 14));
            ImageView iv = new ImageView(ctx);
            iv.setImageResource(iconRes);
            iv.setColorFilter(new PorterDuffColorFilter(pal.onContainer, PorterDuff.Mode.SRC_IN));
            icBox.addView(iv, LayoutHelper.createFrame(21, 21, Gravity.CENTER));
            row.addView(icBox, LayoutHelper.createLinear(40, 40, 0, 0, 14, 0));
        }

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvT = new TextView(ctx);
        tvT.setText(title);
        tvT.setTextColor(pal.ink);
        tvT.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        tvT.setTypeface(AndroidUtilities.bold());
        textCol.addView(tvT);

        if (!TextUtils.isEmpty(subtitle)) {
            TextView tvS = new TextView(ctx);
            tvS.setText(subtitle);
            tvS.setTextColor(pal.inkMuted);
            tvS.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            textCol.addView(tvS, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        }
        row.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 12, 0));

        M3Switch sw = new M3Switch(ctx, initial);
        row.addView(sw, LayoutHelper.createLinear(52, 32));

        row.setOnClickListener(v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (onChange != null) onChange.onChanged(next);
        });
        return row;
    }

    /**
     * Authentic Material You 3 Expressive Switch with growing spring thumb.
     */
    public static final class M3Switch extends View {
        private boolean checked;
        private float progress;
        private ValueAnimator anim;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        public M3Switch(Context context, boolean initial) {
            super(context);
            this.checked = initial;
            this.progress = initial ? 1f : 0f;
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(AndroidUtilities.dpf2(1.8f));
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean on, boolean animate) {
            if (checked == on) return;
            checked = on;
            if (anim != null) anim.cancel();
            if (!animate) {
                progress = on ? 1f : 0f;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(progress, on ? 1f : 0f);
            anim.setDuration(240);
            anim.setInterpolator(new OvershootInterpolator(1.25f));
            anim.addUpdateListener(a -> {
                progress = Math.max(0f, Math.min(1f, (float) a.getAnimatedValue()));
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            HerDesign.Palette pal = HerDesign.palette();
            float r = h * 0.5f;
            rect.set(AndroidUtilities.dpf2(1f), AndroidUtilities.dpf2(1f), w - AndroidUtilities.dpf2(1f), h - AndroidUtilities.dpf2(1f));

            trackPaint.setColor(ColorUtils.blendARGB(pal.surfaceAlt, pal.accent, progress));
            canvas.drawRoundRect(rect, r, r, trackPaint);

            if (progress < 0.98f) {
                borderPaint.setColor(ColorUtils.setAlphaComponent(pal.outline, (int) (220 * (1f - progress))));
                canvas.drawRoundRect(rect, r, r, borderPaint);
            } else if (pal.dark && ColorUtils.calculateLuminance(pal.accent) < 0.22) {
                borderPaint.setColor(Color.argb(64, 255, 255, 255));
                canvas.drawRoundRect(rect, r, r, borderPaint);
            }

            float pad = AndroidUtilities.dpf2(4f);
            float minR = h * 0.25f;
            float maxR = h * 0.37f;
            float thumbR = minR + (maxR - minR) * progress;
            float leftCx = pad + maxR;
            float rightCx = w - pad - maxR;
            float cx = leftCx + (rightCx - leftCx) * progress;
            float cy = h * 0.5f;

            thumbPaint.setColor(ColorUtils.blendARGB(pal.inkMuted, pal.onAccent, progress));
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);
        }
    }

    /**
     * Smooth Material You 3 Segmented Selector with spring-gliding active pill.
     */
    public static final class M3SegmentedBar extends LinearLayout {
        private final TextView[] items;
        private int selectedIndex;
        private final FloatValueHolder xHolder = new FloatValueHolder(0f);
        private final FloatValueHolder wHolder = new FloatValueHolder(0f);
        private final SpringAnimation springX;
        private final SpringAnimation springW;
        private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pillRect = new RectF();
        private boolean initialized;

        public M3SegmentedBar(Context ctx, String[] labels, int initialIndex, OnIntChange onSelect) {
            super(ctx);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setWillNotDraw(false);
            int pad = AndroidUtilities.dp(4);
            setPadding(pad, pad, pad, pad);
            HerDesign.Palette pal = HerDesign.palette();
            setBackground(HerDesign.pill(pal.surfaceAlt));

            selectedIndex = Math.max(0, Math.min(labels.length - 1, initialIndex));
            items = new TextView[labels.length];

            springX = new SpringAnimation(xHolder)
                    .setSpring(new SpringForce(0f).setStiffness(420f).setDampingRatio(0.76f))
                    .addUpdateListener((a, v, vel) -> invalidate());
            springW = new SpringAnimation(wHolder)
                    .setSpring(new SpringForce(0f).setStiffness(420f).setDampingRatio(0.76f))
                    .addUpdateListener((a, v, vel) -> invalidate());

            for (int i = 0; i < labels.length; i++) {
                final int idx = i;
                TextView tv = new TextView(ctx);
                tv.setText(labels[i]);
                tv.setGravity(Gravity.CENTER);
                tv.setSingleLine(true);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, labels.length >= 4 ? 12f : 13f);
                tv.setTypeface(AndroidUtilities.bold());
                tv.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(9), AndroidUtilities.dp(4), AndroidUtilities.dp(9));
                tv.setOnClickListener(v -> {
                    if (selectedIndex == idx) return;
                    selectedIndex = idx;
                    v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    updateLabels();
                    animateTo(idx);
                    if (onSelect != null) onSelect.onChanged(idx);
                });
                items[i] = tv;
                addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
            }
            updateLabels();
        }

        private void updateLabels() {
            HerDesign.Palette pal = HerDesign.palette();
            for (int i = 0; i < items.length; i++) {
                items[i].setTextColor(i == selectedIndex ? pal.onAccent : pal.inkMuted);
            }
        }

        private void animateTo(int idx) {
            View t = items[idx];
            if (t.getWidth() <= 0) return;
            if (!initialized) {
                initialized = true;
                xHolder.setValue(t.getX());
                wHolder.setValue(t.getWidth());
                invalidate();
            } else {
                springX.animateToFinalPosition(t.getX());
                springW.animateToFinalPosition(t.getWidth());
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            View sel = items[selectedIndex];
            if (sel.getWidth() > 0 && !springX.isRunning()) {
                initialized = true;
                xHolder.setValue(sel.getX());
                wHolder.setValue(sel.getWidth());
            }
        }

        @Override
        protected void dispatchDraw(@NonNull Canvas canvas) {
            if (initialized && wHolder.getValue() > 4f) {
                HerDesign.Palette pal = HerDesign.palette();
                pillPaint.setColor(pal.accent);
                float top = getPaddingTop();
                float bot = getHeight() - getPaddingBottom();
                pillRect.set(xHolder.getValue(), top, xHolder.getValue() + wHolder.getValue(), bot);
                float rad = (bot - top) * 0.5f;
                canvas.drawRoundRect(pillRect, rad, rad, pillPaint);
            }
            super.dispatchDraw(canvas);
        }
    }

    /**
     * Smooth Material You 3 Expressive thick slider with live value pill and haptic ticks.
     */
    public static final class M3SliderRow extends LinearLayout {
        private int value;
        private final int min;
        private final int max;
        private final String unit;
        private final TextView valuePill;
        private final View trackView;

        public M3SliderRow(Context ctx, String title, int min, int max, int initial, String unit, OnIntChange onChange) {
            super(ctx);
            this.min = min;
            this.max = max;
            this.value = Math.max(min, Math.min(max, initial));
            this.unit = unit != null ? unit : "";
            setOrientation(VERTICAL);
            setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10));

            HerDesign.Palette pal = HerDesign.palette();
            LinearLayout top = new LinearLayout(ctx);
            top.setOrientation(HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvTitle = new TextView(ctx);
            tvTitle.setText(title);
            tvTitle.setTextColor(pal.ink);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f);
            tvTitle.setTypeface(AndroidUtilities.bold());
            top.addView(tvTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            valuePill = new TextView(ctx);
            valuePill.setText(value + this.unit);
            valuePill.setTextColor(pal.onContainer);
            valuePill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            valuePill.setTypeface(AndroidUtilities.bold());
            valuePill.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
            valuePill.setBackground(HerDesign.pill(pal.container));
            top.addView(valuePill);
            addView(top, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

            trackView = new View(ctx) {
                private final Paint bgP = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint fgP = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint thumbP = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final RectF r = new RectF();

                @Override
                protected void onDraw(@NonNull Canvas canvas) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w <= 0) return;
                    HerDesign.Palette p = HerDesign.palette();
                    float pad = AndroidUtilities.dpf2(10f);
                    float trackW = Math.max(1f, w - pad * 2f);
                    float frac = (M3SliderRow.this.value - min) / (float) Math.max(1, max - min);
                    float cx = pad + trackW * frac;
                    float cy = h * 0.5f;

                    float bgH = AndroidUtilities.dpf2(10f);
                    r.set(pad, cy - bgH * 0.5f, w - pad, cy + bgH * 0.5f);
                    bgP.setColor(p.surfaceAlt);
                    canvas.drawRoundRect(r, bgH * 0.5f, bgH * 0.5f, bgP);

                    float fgH = AndroidUtilities.dpf2(14f);
                    r.set(pad, cy - fgH * 0.5f, Math.max(pad + fgH, cx), cy + fgH * 0.5f);
                    fgP.setColor(p.accent);
                    canvas.drawRoundRect(r, fgH * 0.5f, fgH * 0.5f, fgP);

                    thumbP.setColor(p.onAccent);
                    canvas.drawCircle(cx, cy, AndroidUtilities.dpf2(5.5f), thumbP);
                }

                @Override
                public boolean onTouchEvent(MotionEvent event) {
                    int a = event.getActionMasked();
                    if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE || a == MotionEvent.ACTION_UP) {
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        float pad = AndroidUtilities.dpf2(10f);
                        float frac = Math.max(0f, Math.min(1f, (event.getX() - pad) / Math.max(1f, getWidth() - pad * 2f)));
                        int next = Math.round(min + frac * (max - min));
                        if (next != M3SliderRow.this.value) {
                            M3SliderRow.this.value = next;
                            valuePill.setText(next + M3SliderRow.this.unit);
                            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                            invalidate();
                            if (onChange != null) onChange.onChanged(next);
                        }
                        if (a == MotionEvent.ACTION_UP && getParent() != null) {
                            getParent().requestDisallowInterceptTouchEvent(false);
                        }
                        return true;
                    }
                    return super.onTouchEvent(event);
                }
            };
            addView(trackView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 34));
        }
    }

    /**
     * Full 360-degree interactive HSV Hue bar allowing any color in the spectrum.
     */
    public static final class M3HueBar extends View {
        private float hueDeg;
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbOuter = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbInner = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private LinearGradient spectrum;
        private int lastW = -1;
        private final OnIntChange onColorLive;
        private final OnIntChange onColorCommit;

        public M3HueBar(Context ctx, int initialSeed, OnIntChange onColorLive, OnIntChange onColorCommit) {
            super(ctx);
            this.onColorLive = onColorLive;
            this.onColorCommit = onColorCommit;
            float[] hsl = new float[3];
            ColorUtils.colorToHSL(initialSeed, hsl);
            this.hueDeg = hsl[0];
        }

        public void setColor(int seed) {
            float[] hsl = new float[3];
            ColorUtils.colorToHSL(seed, hsl);
            hueDeg = hsl[0];
            invalidate();
        }

        private int currentSeedColor() {
            return ColorUtils.HSLToColor(new float[]{hueDeg, 0.64f, 0.48f}) | 0xFF000000;
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float pad = AndroidUtilities.dpf2(14f);
            float barH = AndroidUtilities.dpf2(20f);
            float cy = h * 0.5f;
            barRect.set(pad, cy - barH * 0.5f, w - pad, cy + barH * 0.5f);
            if (lastW != w || spectrum == null) {
                lastW = w;
                int[] stops = {
                        0xFFE05263, 0xFFE38B3A, 0xFFD9C23B, 0xFF59B35C,
                        0xFF2FA8A8, 0xFF3E7BE6, 0xFF7B57E0, 0xFFD651A8, 0xFFE05263
                };
                spectrum = new LinearGradient(barRect.left, cy, barRect.right, cy, stops, null, Shader.TileMode.CLAMP);
                barPaint.setShader(spectrum);
            }
            canvas.drawRoundRect(barRect, barH * 0.5f, barH * 0.5f, barPaint);

            float cx = barRect.left + (hueDeg / 360f) * barRect.width();
            thumbOuter.setColor(Color.WHITE);
            thumbOuter.setShadowLayer(AndroidUtilities.dpf2(3f), 0f, AndroidUtilities.dpf2(1f), 0x55000000);
            canvas.drawCircle(cx, cy, AndroidUtilities.dpf2(13f), thumbOuter);

            thumbInner.setColor(currentSeedColor());
            canvas.drawCircle(cx, cy, AndroidUtilities.dpf2(9.5f), thumbInner);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int a = event.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE || a == MotionEvent.ACTION_UP) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                float pad = AndroidUtilities.dpf2(14f);
                float frac = Math.max(0f, Math.min(1f, (event.getX() - pad) / Math.max(1f, getWidth() - pad * 2f)));
                hueDeg = frac * 359f;
                invalidate();
                int c = currentSeedColor();
                if (onColorLive != null) onColorLive.onChanged(c);
                if (a == MotionEvent.ACTION_UP) {
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    if (onColorCommit != null) onColorCommit.onChanged(c);
                }
                return true;
            }
            return super.onTouchEvent(event);
        }
    }

    /**
     * Clean Material You 3 tonal confirmation modal (replaces raw white AlertDialog).
     */
    public static void showConfirmDialog(Context ctx, String title, String message, String confirmLabel, Runnable onConfirm) {
        if (ctx == null) return;
        HerDesign.Palette pal = HerDesign.palette();
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 28));
        card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(18));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18.5f);
        t.setTypeface(AndroidUtilities.bold());
        card.addView(t, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        if (!TextUtils.isEmpty(message)) {
            TextView m = new TextView(ctx);
            m.setText(message);
            m.setTextColor(pal.inkMuted);
            m.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
            card.addView(m, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 18));
        }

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

        TextView ok = new TextView(ctx);
        ok.setText(confirmLabel);
        ok.setTextColor(pal.onAccent);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        ok.setTypeface(AndroidUtilities.bold());
        ok.setGravity(Gravity.CENTER);
        ok.setBackground(HerDesign.pill(pal.accent));
        ok.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) onConfirm.run();
        });
        row.addView(ok, LayoutHelper.createLinear(0, 44, 1f));
        card.addView(row);

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(316), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }

    /**
     * Clean Material You 3 tonal text-input modal (for HEX color, preset import, etc.).
     */
    public static void showInputDialog(Context ctx, String title, String subtitle, String initialValue, String hint, String submitLabel, OnTextSubmit onSubmit) {
        if (ctx == null) return;
        HerDesign.Palette pal = HerDesign.palette();
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HerDesign.squircle(pal.surface, 28));
        card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(18));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(pal.ink);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18.5f);
        t.setTypeface(AndroidUtilities.bold());
        card.addView(t, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        if (!TextUtils.isEmpty(subtitle)) {
            TextView m = new TextView(ctx);
            m.setText(subtitle);
            m.setTextColor(pal.inkMuted);
            m.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
            card.addView(m, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));
        }

        EditText edit = new EditText(ctx);
        edit.setText(initialValue != null ? initialValue : "");
        edit.setHint(hint != null ? hint : "");
        edit.setTextColor(pal.ink);
        edit.setHintTextColor(pal.inkMuted);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        edit.setSingleLine(true);
        edit.setBackground(HerDesign.squircle(pal.surfaceAlt, 16));
        edit.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(12), AndroidUtilities.dp(14), AndroidUtilities.dp(12));
        card.addView(edit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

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

        TextView ok = new TextView(ctx);
        ok.setText(submitLabel);
        ok.setTextColor(pal.onAccent);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        ok.setTypeface(AndroidUtilities.bold());
        ok.setGravity(Gravity.CENTER);
        ok.setBackground(HerDesign.pill(pal.accent));
        ok.setOnClickListener(v -> {
            String val = edit.getText() != null ? edit.getText().toString().trim() : "";
            dialog.dismiss();
            if (onSubmit != null) onSubmit.onSubmit(val);
        });
        row.addView(ok, LayoutHelper.createLinear(0, 44, 1f));
        card.addView(row);

        dialog.setContentView(card, new ViewGroup.LayoutParams(AndroidUtilities.dp(320), ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.show();
    }
}
