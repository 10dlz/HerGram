/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/**
 * Interactive iOS 26 / Liquid Glass optical pill lens with chromatic edge dispersion,
 * spring physics, vertical droplet expansion on drag/slide, and live tab magnification.
 */
public final class HerGlassLens {

    private final View hostView;
    private final FloatValueHolder centerXHolder = new FloatValueHolder(0f);
    private final FloatValueHolder widthHolder = new FloatValueHolder(0f);
    private final FloatValueHolder boostHolder = new FloatValueHolder(0f);

    private final SpringAnimation springX;
    private final SpringAnimation springW;
    private final SpringAnimation springBoost;

    private final RectF lensRect = new RectF();
    private final RectF outerGlowRect = new RectF();
    private final RectF innerSpec = new RectF();

    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPrismPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimOuterGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimSpecTopPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimSpecBotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Matrix prismMatrix = new Matrix();
    private SweepGradient prismShader;
    private SweepGradient prismGlowShader;
    private LinearGradient cachedSheenShader;
    private LinearGradient cachedSpecTopShader;
    private LinearGradient cachedSpecBotShader;
    private float lastGradTop = Float.NaN;
    private float lastGradBottom = Float.NaN;
    private float lastGradBoost = Float.NaN;
    private int lastAlphaRim = -1;
    private int lastAlphaGlow = -1;
    private float lastShaderCx = Float.NaN;
    private float lastShaderCy = Float.NaN;
    private boolean lastDark;

    private boolean initialized;
    private boolean dragging;
    private float targetCenterX;
    private float targetWidth;
    private float prevCenterX;
    private float velocityAngleDeg = 18f;
    private final Runnable settleRunnable = () -> animateBoost(0f);

    public HerGlassLens(@NonNull View hostView) {
        this.hostView = hostView;

        rimPrismPaint.setStyle(Paint.Style.STROKE);
        rimOuterGlowPaint.setStyle(Paint.Style.STROKE);
        rimSpecTopPaint.setStyle(Paint.Style.STROKE);
        rimSpecBotPaint.setStyle(Paint.Style.STROKE);
        sheenPaint.setStyle(Paint.Style.FILL);
        bodyPaint.setStyle(Paint.Style.FILL);

        springX = new SpringAnimation(centerXHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(340f)
                        .setDampingRatio(0.68f))
                .addUpdateListener((anim, value, velocity) -> {
                    float dx = value - prevCenterX;
                    prevCenterX = value;
                    velocityAngleDeg = Math.max(-55f, Math.min(55f, velocityAngleDeg * 0.72f + dx * 1.4f));
                    hostView.invalidate();
                });

        springW = new SpringAnimation(widthHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(360f)
                        .setDampingRatio(0.75f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());

        springBoost = new SpringAnimation(boostHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(300f)
                        .setDampingRatio(0.60f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());
    }

    public static boolean isEnabled() {
        return HerPrefs.glassTabLens();
    }

    public void snapToView(View tab) {
        if (tab == null || tab.getWidth() <= 0) return;
        float cx = tab.getX() + tab.getWidth() * 0.5f;
        float w = tab.getWidth();
        snapTo(cx, w);
    }

    public void snapTo(float cx, float w) {
        initialized = true;
        targetCenterX = cx;
        targetWidth = w;
        prevCenterX = cx;
        springX.cancel();
        springW.cancel();
        centerXHolder.setValue(cx);
        widthHolder.setValue(w);
        hostView.invalidate();
    }

    public void animateToView(View tab, boolean animated) {
        if (tab == null || tab.getWidth() <= 0) return;
        animateTo(tab.getX() + tab.getWidth() * 0.5f, tab.getWidth(), animated);
    }

    public void animateTo(float cx, float w, boolean animated) {
        targetCenterX = cx;
        targetWidth = w;
        if (!initialized || !animated || w <= 0f) {
            snapTo(cx, w);
            return;
        }
        if (Math.abs(centerXHolder.getValue() - cx) > 2f) {
            pulseBoost(0.88f, 360L);
        }
        springX.animateToFinalPosition(cx);
        springW.animateToFinalPosition(w);
    }

    public void onDragStart(View selectedTab, float clampedX, float interpolatedWidth) {
        dragging = true;
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        if (!initialized && selectedTab != null && selectedTab.getWidth() > 0) {
            snapToView(selectedTab);
        } else if (!initialized) {
            snapTo(clampedX, interpolatedWidth);
        }
        targetCenterX = clampedX;
        targetWidth = interpolatedWidth;
        springX.animateToFinalPosition(clampedX);
        if (interpolatedWidth > 0f) {
            springW.animateToFinalPosition(interpolatedWidth);
        }
        animateBoost(1f);
    }

    public void onDragMove(float clampedX, float interpolatedWidth) {
        if (!dragging) return;
        targetCenterX = clampedX;
        targetWidth = interpolatedWidth;
        springX.animateToFinalPosition(clampedX);
        if (interpolatedWidth > 0f) {
            springW.animateToFinalPosition(interpolatedWidth);
        }
    }

    public void onDragEnd(View finalTab) {
        dragging = false;
        if (finalTab != null && finalTab.getWidth() > 0) {
            targetCenterX = finalTab.getX() + finalTab.getWidth() * 0.5f;
            targetWidth = finalTab.getWidth();
            springX.animateToFinalPosition(targetCenterX);
            springW.animateToFinalPosition(targetWidth);
        }
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        AndroidUtilities.runOnUIThread(settleRunnable, 220L);
    }

    public void ensureTargetSynced(View selectedTab) {
        if (dragging || selectedTab == null || selectedTab.getWidth() <= 0) return;
        float cx = selectedTab.getX() + selectedTab.getWidth() * 0.5f;
        float w = selectedTab.getWidth();
        if (!initialized) {
            snapTo(cx, w);
        } else if (!springX.isRunning() && (Math.abs(cx - targetCenterX) > 1f || Math.abs(w - targetWidth) > 1f)) {
            snapTo(cx, w);
        }
    }

    private void pulseBoost(float peak, long holdMs) {
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        animateBoost(peak);
        AndroidUtilities.runOnUIThread(settleRunnable, holdMs);
    }

    private void animateBoost(float target) {
        springBoost.animateToFinalPosition(Math.max(0f, Math.min(1.15f, target)));
    }

    /**
     * Returns optical scale factor (>= 1.0) for a tab near the moving lens droplet.
     */
    public float childOpticalScale(View child) {
        if (!initialized || child == null || child.getWidth() <= 0) {
            return 1f;
        }
        float boost = Math.max(0f, Math.min(1f, boostHolder.getValue()));
        if (boost < 0.02f) return 1f;
        float cx = centerXHolder.getValue();
        float w = Math.max(child.getWidth(), widthHolder.getValue());
        float childCx = child.getX() + child.getWidth() * 0.5f;
        float dist = Math.abs(cx - childCx);
        float prox = Math.max(0f, 1f - dist / Math.max(1f, w * 0.82f));
        return 1f + 0.075f * boost * prox;
    }

    /**
     * Draws the translucent frosted body + chromatic dispersion rim into the host canvas.
     */
    public void draw(@NonNull Canvas canvas, @NonNull ViewGroup host, int padTop, int padBottom) {
        if (!initialized || host.getHeight() <= 0) return;
        float cx = centerXHolder.getValue();
        float w = widthHolder.getValue();
        if (w <= 4f) return;

        float boost = Math.max(0f, Math.min(1.15f, boostHolder.getValue()));
        float baseHeight = Math.max(AndroidUtilities.dp(34), host.getHeight() - padTop - padBottom);
        float centerY = padTop + baseHeight * 0.5f;

        // Expand droplet radially (especially vertically beyond bar edges when sliding!)
        float bulgeX = AndroidUtilities.dpf2(5.5f * boost);
        float bulgeY = AndroidUtilities.dpf2(8.0f * boost);
        float halfW = w * 0.5f + bulgeX;
        float halfH = baseHeight * 0.5f + bulgeY;

        lensRect.set(cx - halfW, centerY - halfH, cx + halfW, centerY + halfH);
        float r = Math.min(lensRect.width(), lensRect.height()) * 0.5f;

        final boolean dark = Theme.isCurrentThemeDark();
        final int accent = HerDesign.palette().accent;
        final int chromLvl = HerPrefs.glassChromaticLevel(); // 0=soft, 1=balanced, 2=vivid
        final float chromMul = chromLvl == 0 ? 0.55f : (chromLvl == 2 ? 1.45f : 1.0f);

        // 1. Frosted liquid glass body fill
        int baseFill = dark
                ? ColorUtils.blendARGB(0x28FFFFFF, accent, 0.14f)
                : ColorUtils.blendARGB(0x46FFFFFF, accent, 0.10f);
        if (boost > 0.02f) {
            baseFill = ColorUtils.setAlphaComponent(
                    baseFill,
                    Math.min(210, (int) (Color.alpha(baseFill) + 38 * boost))
            );
        }
        bodyPaint.setColor(baseFill);
        canvas.drawRoundRect(lensRect, r, r, bodyPaint);

        // 2. Curved top glass sheen gradient (cached across identical geometry/boost frames)
        innerSpec.set(lensRect);
        innerSpec.inset(AndroidUtilities.dpf2(0.8f), AndroidUtilities.dpf2(0.8f));
        boolean needVerticalRebuild = cachedSheenShader == null
                || lastDark != dark
                || Math.abs(lastGradTop - lensRect.top) > 0.5f
                || Math.abs(lastGradBottom - lensRect.bottom) > 0.5f
                || Math.abs(lastGradBoost - boost) > 0.015f;
        if (needVerticalRebuild) {
            lastDark = dark;
            lastGradTop = lensRect.top;
            lastGradBottom = lensRect.bottom;
            lastGradBoost = boost;

            int sheenTop = dark ? Color.argb((int) (46 + 44 * boost), 255, 255, 255)
                                : Color.argb((int) (96 + 52 * boost), 255, 255, 255);
            int sheenBot = Color.argb((int) (10 + 18 * boost), 255, 255, 255);
            cachedSheenShader = new LinearGradient(
                    lensRect.left, lensRect.top,
                    lensRect.left, lensRect.bottom,
                    new int[]{sheenTop, Color.TRANSPARENT, sheenBot},
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
            );
            cachedSpecTopShader = new LinearGradient(
                    innerSpec.left, innerSpec.top,
                    innerSpec.left, innerSpec.centerY(),
                    Color.argb(Math.min(240, (int) ((dark ? 130 : 190) + 75 * boost)), 255, 255, 255),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
            );
            cachedSpecBotShader = new LinearGradient(
                    innerSpec.left, innerSpec.centerY(),
                    innerSpec.left, innerSpec.bottom,
                    Color.TRANSPARENT,
                    Color.argb(Math.min(200, (int) ((dark ? 70 : 110) + 60 * boost)), 255, 215, 165),
                    Shader.TileMode.CLAMP
            );
        }
        sheenPaint.setShader(cachedSheenShader);
        canvas.drawRoundRect(lensRect, r, r, sheenPaint);

        // 3. Chromatic dispersion prism rim (matches iOS 26 / reference MP4 cyan-amber-violet edges)
        float prismStrength = Math.max(0.18f, Math.min(1f, 0.18f + 0.92f * boost)) * chromMul;
        int alphaRim = Math.min(245, (int) (175 * prismStrength));
        int alphaGlow = Math.min(180, (int) (85 * prismStrength));

        if (prismShader == null || lastAlphaRim != alphaRim || lastAlphaGlow != alphaGlow
                || Math.abs(lastShaderCx - cx) > 0.5f || Math.abs(lastShaderCy - centerY) > 0.5f) {
            lastAlphaRim = alphaRim;
            lastAlphaGlow = alphaGlow;
            lastShaderCx = cx;
            lastShaderCy = centerY;

            int cCyan = Color.argb(alphaRim, 94, 224, 255);
            int cAmber = Color.argb(alphaRim, 255, 196, 86);
            int cRose = Color.argb((int) (alphaRim * 0.85f), 244, 114, 182);
            int cViolet = Color.argb((int) (alphaRim * 0.90f), 167, 139, 250);
            int cWhite = Color.argb(Math.min(255, (int) (alphaRim * 0.95f)), 255, 255, 255);
            prismShader = new SweepGradient(
                    cx, centerY,
                    new int[]{cCyan, cWhite, cAmber, cRose, cViolet, cCyan},
                    new float[]{0f, 0.22f, 0.48f, 0.68f, 0.84f, 1f}
            );

            int gCyan = Color.argb(alphaGlow, 56, 189, 248);
            int gAmber = Color.argb(alphaGlow, 245, 158, 11);
            int gViolet = Color.argb(alphaGlow, 139, 92, 246);
            prismGlowShader = new SweepGradient(cx, centerY, new int[]{gCyan, gAmber, gViolet, gCyan}, null);
        }

        prismMatrix.setRotate(-32f + velocityAngleDeg, cx, centerY);
        prismShader.setLocalMatrix(prismMatrix);
        rimPrismPaint.setShader(prismShader);
        rimPrismPaint.setStrokeWidth(AndroidUtilities.dpf2(1.4f + 1.1f * boost));
        canvas.drawRoundRect(lensRect, r, r, rimPrismPaint);

        if (boost > 0.04f && chromLvl > 0 && prismGlowShader != null) {
            prismGlowShader.setLocalMatrix(prismMatrix);
            outerGlowRect.set(lensRect);
            outerGlowRect.inset(-AndroidUtilities.dpf2(1.0f), -AndroidUtilities.dpf2(1.0f));
            rimOuterGlowPaint.setShader(prismGlowShader);
            rimOuterGlowPaint.setStrokeWidth(AndroidUtilities.dpf2(3.2f * boost * Math.min(1.2f, chromMul)));
            canvas.drawRoundRect(outerGlowRect, r + AndroidUtilities.dpf2(1f), r + AndroidUtilities.dpf2(1f), rimOuterGlowPaint);
        }

        // 4. Crisp specular top/bottom lens edge highlights
        float ir = Math.max(1f, r - AndroidUtilities.dpf2(0.8f));
        rimSpecTopPaint.setStrokeWidth(AndroidUtilities.dpf2(0.95f));
        rimSpecTopPaint.setShader(cachedSpecTopShader);
        canvas.drawRoundRect(innerSpec, ir, ir, rimSpecTopPaint);

        rimSpecBotPaint.setStrokeWidth(AndroidUtilities.dpf2(0.85f));
        rimSpecBotPaint.setShader(cachedSpecBotShader);
        canvas.drawRoundRect(innerSpec, ir, ir, rimSpecBotPaint);
    }
}
