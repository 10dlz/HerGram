/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import org.telegram.messenger.AndroidUtilities;

/**
 * 1:1 iPhone iOS 26 Liquid Glass optical capsule + Material You 3 sliding pill engine.
 *
 * - At rest: ultra-clean flush frosted pill inside the dock (zero tacky rainbow rings).
 * - In motion / tap / finger scrub / ViewPager swipe: physically expands into a convex
 *   crystal droplet with velocity squash & stretch, optical child magnification + parallax,
 *   lower caustic bounce, and physically-offset Fresnel cyan/amber edge dispersion that
 *   dissolves cleanly back to clear frosted glass upon landing.
 */
public final class HerGlassLens {

    private final View hostView;
    private final FloatValueHolder centerXHolder = new FloatValueHolder(0f);
    private final FloatValueHolder widthHolder = new FloatValueHolder(0f);
    private final FloatValueHolder boostHolder = new FloatValueHolder(0f);
    private final FloatValueHolder stretchHolder = new FloatValueHolder(0f);

    private final SpringAnimation springX;
    private final SpringAnimation springW;
    private final SpringAnimation springBoost;
    private final SpringAnimation springStretch;

    private final RectF lensRect = new RectF();
    private final RectF shadowRect = new RectF();
    private final RectF innerRect = new RectF();
    private final RectF fringeRectA = new RectF();
    private final RectF fringeRectB = new RectF();

    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint causticPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimWhitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimCyanPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimWarmPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private LinearGradient cachedSheenShader;
    private LinearGradient cachedCausticShader;
    private LinearGradient cachedRimWhiteShader;
    private LinearGradient cachedRimCyanShader;
    private LinearGradient cachedRimWarmShader;
    private float lastGradTop = Float.NaN;
    private float lastGradBottom = Float.NaN;
    private float lastGradBoost = Float.NaN;
    private boolean lastDark;

    private boolean initialized;
    private boolean dragging;
    private boolean pagerTracking;
    private float targetCenterX;
    private float targetWidth;
    private float prevCenterX;
    private float smoothVelocity;
    private View lastTargetView;
    private final Runnable settleRunnable = this::settleLens;

    private void settleLens() {
        if (!dragging && !pagerTracking) {
            animateBoost(0f);
            if (springStretch != null) {
                springStretch.animateToFinalPosition(0f);
            }
        }
    }

    public HerGlassLens(@NonNull View hostView) {
        this.hostView = hostView;

        shadowPaint.setStyle(Paint.Style.FILL);
        bodyPaint.setStyle(Paint.Style.FILL);
        sheenPaint.setStyle(Paint.Style.FILL);
        causticPaint.setStyle(Paint.Style.FILL);

        rimWhitePaint.setStyle(Paint.Style.STROKE);
        rimCyanPaint.setStyle(Paint.Style.STROKE);
        rimWarmPaint.setStyle(Paint.Style.STROKE);

        springX = new SpringAnimation(centerXHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(380f)
                        .setDampingRatio(0.74f))
                .addUpdateListener((anim, value, velocity) -> {
                    float dx = value - prevCenterX;
                    prevCenterX = value;
                    smoothVelocity = smoothVelocity * 0.65f + dx * 0.35f;
                    float targetStretch = Math.max(-1f, Math.min(1f, smoothVelocity / AndroidUtilities.dpf2(18f)));
                    stretchHolder.setValue(targetStretch);
                    hostView.invalidate();
                });

        springW = new SpringAnimation(widthHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(400f)
                        .setDampingRatio(0.78f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());

        springBoost = new SpringAnimation(boostHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(310f)
                        .setDampingRatio(0.66f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());

        springStretch = new SpringAnimation(stretchHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(280f)
                        .setDampingRatio(0.58f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());
    }

    public static boolean isEnabled() {
        return HerPrefs.navBarStyle() != HerPrefs.NAV_STOCK;
    }

    public static boolean isGlassStyle() {
        return HerPrefs.navBarStyle() == HerPrefs.NAV_IOS26_GLASS;
    }

    public boolean isAnimating() {
        return dragging || pagerTracking || springX.isRunning() || springW.isRunning() || boostHolder.getValue() > 0.02f;
    }

    public void snapToView(View tab, float cx, float w) {
        if (w <= 0f) return;
        lastTargetView = tab;
        snapTo(cx, w);
    }

    public void snapToView(View tab) {
        if (tab == null || tab.getWidth() <= 0) return;
        snapToView(tab, tab.getX() + tab.getWidth() * 0.5f, tab.getWidth());
    }

    public void snapTo(float cx, float w) {
        initialized = true;
        targetCenterX = cx;
        targetWidth = w;
        prevCenterX = cx;
        smoothVelocity = 0f;
        springX.cancel();
        springW.cancel();
        centerXHolder.setValue(cx);
        widthHolder.setValue(w);
        stretchHolder.setValue(0f);
        hostView.invalidate();
    }

    public void animateToView(View tab, boolean animated) {
        if (tab == null || tab.getWidth() <= 0) return;
        animateTo(tab, tab.getX() + tab.getWidth() * 0.5f, tab.getWidth(), animated);
    }

    public void animateTo(View tab, float cx, float w, boolean animated) {
        if (w <= 0f) return;
        if (dragging || pagerTracking) {
            lastTargetView = tab;
            return;
        }
        // Prevent redundant boost resets when ViewPager / layout fires setSelected repeatedly for the same tab
        if (initialized && tab != null && tab == lastTargetView && Math.abs(targetCenterX - cx) < 2f && Math.abs(targetWidth - w) < 2f) {
            return;
        }
        lastTargetView = tab;
        targetCenterX = cx;
        targetWidth = w;
        if (!initialized || !animated) {
            snapTo(cx, w);
            return;
        }
        float travel = Math.abs(centerXHolder.getValue() - cx);
        if (travel > AndroidUtilities.dpf2(4f)) {
            float peak = isGlassStyle() ? Math.min(1.0f, 0.72f + travel / AndroidUtilities.dpf2(260f)) : 0.45f;
            pulseBoost(peak, 250L);
        }
        springX.animateToFinalPosition(cx);
        springW.animateToFinalPosition(w);
    }

    /**
     * Smoothly tracks ViewPager swipe progress pixel-for-pixel without jumping or re-triggering boosts.
     */
    public void setPagerProgress(float cx, float w, float midSwipeFactor, boolean active) {
        if (!active) {
            if (pagerTracking) {
                pagerTracking = false;
                AndroidUtilities.cancelRunOnUIThread(settleRunnable);
                AndroidUtilities.runOnUIThread(settleRunnable, 90L);
            }
            return;
        }
        if (w <= 0f) return;
        pagerTracking = true;
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        if (!initialized) {
            snapTo(cx, w);
        }
        float dx = cx - centerXHolder.getValue();
        smoothVelocity = smoothVelocity * 0.6f + dx * 0.4f;
        prevCenterX = cx;
        targetCenterX = cx;
        targetWidth = w;
        springX.cancel();
        springW.cancel();
        centerXHolder.setValue(cx);
        widthHolder.setValue(w);
        stretchHolder.setValue(Math.max(-1f, Math.min(1f, smoothVelocity / AndroidUtilities.dpf2(16f))));
        animateBoost(isGlassStyle() ? Math.min(1.0f, 0.25f + midSwipeFactor * 0.78f) : midSwipeFactor * 0.4f);
        hostView.invalidate();
    }

    public void onDragStart(View selectedTab, float cx, float w) {
        dragging = true;
        pagerTracking = false;
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        if (!initialized && selectedTab != null && selectedTab.getWidth() > 0) {
            snapToView(selectedTab);
        } else if (!initialized) {
            snapTo(cx, w);
        }
        targetCenterX = cx;
        targetWidth = w;
        springX.animateToFinalPosition(cx);
        if (w > 0f) {
            springW.animateToFinalPosition(w);
        }
        animateBoost(isGlassStyle() ? 1.0f : 0.55f);
    }

    public void onDragMove(float cx, float w) {
        if (!dragging) return;
        targetCenterX = cx;
        targetWidth = w;
        springX.animateToFinalPosition(cx);
        if (w > 0f) {
            springW.animateToFinalPosition(w);
        }
    }

    public void onDragEnd(View finalTab, float cx, float w) {
        dragging = false;
        if (finalTab != null && w > 0f) {
            lastTargetView = finalTab;
            targetCenterX = cx;
            targetWidth = w;
            springX.animateToFinalPosition(cx);
            springW.animateToFinalPosition(w);
        }
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        AndroidUtilities.runOnUIThread(settleRunnable, 140L);
    }

    public void onDragEnd(View finalTab) {
        if (finalTab != null && finalTab.getWidth() > 0) {
            onDragEnd(finalTab, finalTab.getX() + finalTab.getWidth() * 0.5f, finalTab.getWidth());
        } else {
            onDragEnd(null, targetCenterX, targetWidth);
        }
    }

    public void ensureTargetSynced(View selectedTab, float cx, float w) {
        if (dragging || pagerTracking || selectedTab == null || w <= 0f) return;
        if (!initialized) {
            snapToView(selectedTab, cx, w);
        } else if (!springX.isRunning() && !springW.isRunning()
                && (Math.abs(cx - targetCenterX) > 2f || Math.abs(w - targetWidth) > 2f)) {
            lastTargetView = selectedTab;
            snapTo(cx, w);
        }
    }

    public void ensureTargetSynced(View selectedTab) {
        if (selectedTab == null || selectedTab.getWidth() <= 0) return;
        ensureTargetSynced(selectedTab, selectedTab.getX() + selectedTab.getWidth() * 0.5f, selectedTab.getWidth());
    }

    private void pulseBoost(float peak, long holdMs) {
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        animateBoost(peak);
        AndroidUtilities.runOnUIThread(settleRunnable, holdMs);
    }

    private void animateBoost(float target) {
        springBoost.animateToFinalPosition(Math.max(0f, Math.min(1.12f, target)));
    }

    /**
     * Optical magnification factor under the convex glass droplet (>= 1.0).
     */
    public float childOpticalScale(View child, float childCx) {
        if (!initialized || child == null || child.getWidth() <= 0) {
            return 1f;
        }
        float boost = Math.max(0f, Math.min(1f, boostHolder.getValue()));
        if (boost < 0.015f) return 1f;
        float cx = centerXHolder.getValue();
        float w = Math.max(child.getWidth(), widthHolder.getValue());
        float dist = Math.abs(cx - childCx);
        float prox = Math.max(0f, 1f - dist / Math.max(1f, w * 0.85f));
        float smoothProx = prox * prox * (3f - 2f * prox);
        float maxZoom = isGlassStyle() ? 0.125f : 0.055f;
        return 1f + maxZoom * boost * smoothProx;
    }

    public float childOpticalScale(View child) {
        if (child == null) return 1f;
        return childOpticalScale(child, child.getX() + child.getWidth() * 0.5f);
    }

    /**
     * Subtle refraction parallax offset as the curved glass edge sweeps over an icon.
     */
    public float childParallaxX(View child, float childCx) {
        if (!initialized || !isGlassStyle() || child == null || child.getWidth() <= 0) return 0f;
        float boost = Math.max(0f, Math.min(1f, boostHolder.getValue()));
        if (boost < 0.05f) return 0f;
        float cx = centerXHolder.getValue();
        float w = Math.max(child.getWidth(), widthHolder.getValue());
        float delta = childCx - cx;
        float norm = delta / Math.max(1f, w * 0.8f);
        if (Math.abs(norm) >= 1f) return 0f;
        return -norm * (1f - Math.abs(norm)) * AndroidUtilities.dpf2(5.5f) * boost;
    }

    public float childParallaxX(View child) {
        if (child == null) return 0f;
        return childParallaxX(child, child.getX() + child.getWidth() * 0.5f);
    }

    /**
     * Draws either 1:1 iPhone iOS 26 Liquid Glass droplet or clean Material You 3 tonal pill.
     */
    public void draw(@NonNull Canvas canvas, @NonNull ViewGroup host, int padTop, int padBottom) {
        if (!initialized || host.getHeight() <= 0) return;
        float cx = centerXHolder.getValue();
        float w = widthHolder.getValue();
        if (w <= 4f) return;

        final int style = HerPrefs.navBarStyle();
        if (style == HerPrefs.NAV_STOCK) return;

        final float boost = Math.max(0f, Math.min(1.12f, boostHolder.getValue()));
        final float stretch = Math.abs(stretchHolder.getValue());
        final float signedVel = stretchHolder.getValue();
        final float baseHeight = Math.max(AndroidUtilities.dp(34), host.getHeight() - padTop - padBottom);
        final float centerY = padTop + baseHeight * 0.5f;

        if (style == HerPrefs.NAV_M3_PILL || style == HerPrefs.NAV_MINIMAL_NO_PLAQUE) {
            drawMaterialYouPill(canvas, cx, centerY, w, baseHeight, boost, stretch, style == HerPrefs.NAV_MINIMAL_NO_PLAQUE);
            return;
        }

        drawIos26LiquidGlass(canvas, cx, centerY, w, baseHeight, boost, stretch, signedVel);
    }

    private void drawMaterialYouPill(Canvas canvas, float cx, float centerY, float w, float baseHeight,
                                     float boost, float stretch, boolean minimal) {
        HerDesign.Palette pal = HerDesign.palette();
        float extraX = AndroidUtilities.dpf2(3.5f * boost + 6.0f * stretch);
        float extraY = AndroidUtilities.dpf2(minimal ? 1.5f * boost : -1.5f + 2.0f * boost);
        float halfW = (minimal ? Math.min(w * 0.86f, AndroidUtilities.dp(72)) : w) * 0.5f + extraX;
        float halfH = (minimal ? Math.min(baseHeight * 0.86f, AndroidUtilities.dp(38)) : baseHeight) * 0.5f + extraY;

        lensRect.set(cx - halfW, centerY - halfH, cx + halfW, centerY + halfH);
        float r = Math.min(lensRect.width(), lensRect.height()) * 0.5f;

        int fill = pal.dark
                ? ColorUtils.setAlphaComponent(pal.accent, minimal ? 52 : 44)
                : ColorUtils.setAlphaComponent(pal.accent, minimal ? 42 : 34);
        bodyPaint.setShader(null);
        bodyPaint.setColor(fill);
        canvas.drawRoundRect(lensRect, r, r, bodyPaint);
    }

    private void drawIos26LiquidGlass(Canvas canvas, float cx, float centerY, float w, float baseHeight,
                                      float boost, float stretch, float signedVel) {
        final boolean dark = HerTheme.isEffectiveDark();
        final int chromLvl = HerPrefs.glassChromaticLevel(); // 0=soft, 1=iPhone, 2=vivid

        // Liquid droplet expansion + velocity squash & stretch
        float stretchPx = AndroidUtilities.dpf2(7.5f * stretch * Math.max(0.25f, boost));
        float squashY = AndroidUtilities.dpf2(1.8f * stretch * boost);
        float bulgeX = AndroidUtilities.dpf2(5.5f * boost) + stretchPx;
        float bulgeY = AndroidUtilities.dpf2(8.5f * boost) - squashY;

        float halfW = w * 0.5f + bulgeX;
        float halfH = baseHeight * 0.5f + bulgeY;
        lensRect.set(cx - halfW, centerY - halfH, cx + halfW, centerY + halfH);
        float r = Math.min(lensRect.width(), lensRect.height()) * 0.5f;

        // 1. Soft physical elevation shadow (grows as droplet lifts off the bar)
        if (boost > 0.02f || !dark) {
            float shAlpha = dark ? (0.34f * boost) : (0.07f + 0.12f * boost);
            shadowRect.set(lensRect);
            shadowRect.offset(0f, AndroidUtilities.dpf2(1.5f + 2.5f * boost));
            shadowRect.inset(-AndroidUtilities.dpf2(1.0f * boost), -AndroidUtilities.dpf2(0.8f * boost));
            shadowPaint.setColor(Color.argb((int) (255 * Math.min(0.45f, shAlpha)), 0, 0, 0));
            canvas.drawRoundRect(shadowRect, r + AndroidUtilities.dpf2(1f), r + AndroidUtilities.dpf2(1f), shadowPaint);
        }

        // 2. Translucent frosted glass interior (cleaner & clearer during lift, quiet at rest)
        int restFill = dark ? Color.argb(34, 255, 255, 255) : Color.argb(214, 255, 255, 255);
        int activeFill = dark ? Color.argb(46, 245, 248, 255) : Color.argb(198, 255, 255, 255);
        bodyPaint.setShader(null);
        bodyPaint.setColor(ColorUtils.blendARGB(restFill, activeFill, Math.min(1f, boost)));
        canvas.drawRoundRect(lensRect, r, r, bodyPaint);

        // 3. Cached vertical glass sheen + lower caustic reflection shaders
        innerRect.set(lensRect);
        innerRect.inset(AndroidUtilities.dpf2(0.75f), AndroidUtilities.dpf2(0.75f));
        boolean rebuild = cachedSheenShader == null
                || lastDark != dark
                || Math.abs(lastGradTop - lensRect.top) > 0.5f
                || Math.abs(lastGradBottom - lensRect.bottom) > 0.5f
                || Math.abs(lastGradBoost - boost) > 0.02f;
        if (rebuild) {
            lastDark = dark;
            lastGradTop = lensRect.top;
            lastGradBottom = lensRect.bottom;
            lastGradBoost = boost;

            // Curved upper glass highlight (glossy crystal dome)
            int topSheen = Color.argb((int) ((dark ? 42 : 110) + (dark ? 54 : 65) * boost), 255, 255, 255);
            int midClear = Color.argb(0, 255, 255, 255);
            int botBounce = Color.argb((int) ((dark ? 12 : 28) + (dark ? 32 : 42) * boost), 255, 255, 255);
            cachedSheenShader = new LinearGradient(
                    lensRect.left, lensRect.top,
                    lensRect.left, lensRect.bottom,
                    new int[]{topSheen, midClear, midClear, botBounce},
                    new float[]{0f, 0.36f, 0.78f, 1f},
                    Shader.TileMode.CLAMP
            );

            // Bottom inner caustic crescent glow (signature iOS 26 liquid lens refraction)
            cachedCausticShader = new LinearGradient(
                    innerRect.left, innerRect.centerY(),
                    innerRect.left, innerRect.bottom,
                    Color.TRANSPARENT,
                    Color.argb((int) ((dark ? 44 : 58) * boost), 220, 240, 255),
                    Shader.TileMode.CLAMP
            );

            // Hairline specular glass bevel (subtle at rest, crisp diamond edge during lift)
            int rimTopA = Math.min(250, (int) ((dark ? 68 : 195) + (dark ? 155 : 55) * boost));
            int rimMidA = Math.min(180, (int) ((dark ? 18 : 45) + (dark ? 75 : 65) * boost));
            int rimBotA = Math.min(210, (int) ((dark ? 36 : 95) + (dark ? 115 : 80) * boost));
            cachedRimWhiteShader = new LinearGradient(
                    lensRect.left, lensRect.top,
                    lensRect.left, lensRect.bottom,
                    new int[]{
                            Color.argb(rimTopA, 255, 255, 255),
                            Color.argb(rimMidA, 255, 255, 255),
                            Color.argb(rimBotA, 255, 255, 255)
                    },
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
            );

            // Micro-chromatic Fresnel edge dispersion shaders (ONLY active while moving/lifting!)
            float chromMul = chromLvl == 0 ? 0.45f : (chromLvl == 2 ? 1.35f : 0.92f);
            int cAlpha = Math.min(210, (int) (145 * boost * chromMul));
            int wAlpha = Math.min(190, (int) (125 * boost * chromMul));
            cachedRimCyanShader = new LinearGradient(
                    lensRect.left, lensRect.top,
                    lensRect.right, lensRect.bottom,
                    new int[]{
                            Color.argb(cAlpha, 96, 224, 255),
                            Color.argb(cAlpha / 5, 130, 232, 255),
                            Color.argb((int) (cAlpha * 0.72f), 165, 195, 255)
                    },
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP
            );
            cachedRimWarmShader = new LinearGradient(
                    lensRect.right, lensRect.top,
                    lensRect.left, lensRect.bottom,
                    new int[]{
                            Color.argb(wAlpha, 255, 204, 128),
                            Color.argb(wAlpha / 5, 255, 165, 185),
                            Color.argb((int) (wAlpha * 0.75f), 220, 155, 255)
                    },
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP
            );
        }

        sheenPaint.setShader(cachedSheenShader);
        canvas.drawRoundRect(lensRect, r, r, sheenPaint);

        if (boost > 0.04f) {
            float ir = Math.max(1f, r - AndroidUtilities.dpf2(0.75f));
            causticPaint.setShader(cachedCausticShader);
            canvas.drawRoundRect(innerRect, ir, ir, causticPaint);
        }

        // 4. Micro-chromatic Fresnel dispersion edges (strictly during lift/slide, zero rainbow at rest!)
        if (boost > 0.06f) {
            float dir = signedVel >= 0f ? 1f : -1f;
            float shiftX = AndroidUtilities.dpf2((0.9f + 0.7f * stretch) * boost) * dir;
            float shiftY = AndroidUtilities.dpf2(0.55f * boost);

            fringeRectA.set(lensRect);
            fringeRectA.offset(-shiftX, -shiftY);
            rimCyanPaint.setShader(cachedRimCyanShader);
            rimCyanPaint.setStrokeWidth(AndroidUtilities.dpf2(0.95f + 0.45f * boost));
            canvas.drawRoundRect(fringeRectA, r, r, rimCyanPaint);

            fringeRectB.set(lensRect);
            fringeRectB.offset(shiftX, shiftY);
            rimWarmPaint.setShader(cachedRimWarmShader);
            rimWarmPaint.setStrokeWidth(AndroidUtilities.dpf2(0.95f + 0.45f * boost));
            canvas.drawRoundRect(fringeRectB, r, r, rimWarmPaint);
        }

        // 5. Crisp pure specular glass bevel rim
        rimWhitePaint.setShader(cachedRimWhiteShader);
        rimWhitePaint.setStrokeWidth(AndroidUtilities.dpf2(0.8f + 0.6f * boost));
        canvas.drawRoundRect(lensRect, r, r, rimWhitePaint);
    }
}
