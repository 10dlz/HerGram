/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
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
 * 1:1 Liquid Glass Optical Droplet engine (3-pass renderer):
 *   Pass 1 (drawBase): dock glass bevel + lifted droplet shadow + translucent refractive core
 *   Pass 2 (host clipped pass via getDropletPath + getMagnification): real optical magnifying lens
 *           that magnifies & refracts only the exact pixels inside the curved droplet boundary
 *   Pass 3 (drawOverGlass): glossy convex top specular dome, luminous lower caustic crescent,
 *           Fresnel chromatic dispersion fringes, and razor-sharp gleaming crystal rim.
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
    private final RectF dockRect = new RectF();
    private final Path dropletPath = new Path();

    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint causticPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimWhitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimCyanPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimWarmPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dockRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float currentCornerRadius;
    private float currentCenterY;
    private float currentBoost;
    private float currentStretch;
    private float currentSignedVel;

    private boolean initialized;
    private boolean dragging;
    private boolean pagerTracking;
    private boolean touchDown;
    private float targetCenterX;
    private float targetWidth;
    private float prevCenterX;
    private float smoothVelocity;
    private View lastTargetView;

    private final Runnable settleRunnable = this::settleLens;

    public HerGlassLens(@NonNull View hostView) {
        this.hostView = hostView;

        shadowPaint.setStyle(Paint.Style.FILL);
        bodyPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.FILL);
        sheenPaint.setStyle(Paint.Style.FILL);
        causticPaint.setStyle(Paint.Style.FILL);

        rimWhitePaint.setStyle(Paint.Style.STROKE);
        rimCyanPaint.setStyle(Paint.Style.STROKE);
        rimWarmPaint.setStyle(Paint.Style.STROKE);
        dockRimPaint.setStyle(Paint.Style.STROKE);

        springX = new SpringAnimation(centerXHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(340f)
                        .setDampingRatio(0.68f))
                .addUpdateListener((anim, value, velocity) -> {
                    float dx = value - prevCenterX;
                    prevCenterX = value;
                    smoothVelocity = smoothVelocity * 0.62f + dx * 0.38f;
                    float targetStretch = Math.max(-1.15f, Math.min(1.15f, smoothVelocity / AndroidUtilities.dpf2(15f)));
                    stretchHolder.setValue(targetStretch);
                    hostView.invalidate();
                });

        springW = new SpringAnimation(widthHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(380f)
                        .setDampingRatio(0.74f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());

        springBoost = new SpringAnimation(boostHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(290f)
                        .setDampingRatio(0.60f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());

        springStretch = new SpringAnimation(stretchHolder)
                .setSpring(new SpringForce(0f)
                        .setStiffness(250f)
                        .setDampingRatio(0.52f))
                .addUpdateListener((anim, value, velocity) -> hostView.invalidate());
    }

    private void settleLens() {
        if (!dragging && !pagerTracking && !touchDown) {
            animateBoost(0f);
            if (springStretch != null) {
                springStretch.animateToFinalPosition(0f);
            }
        }
    }

    public static boolean isEnabled() {
        return HerPrefs.navBarStyle() != HerPrefs.NAV_STOCK;
    }

    public static boolean isGlassStyle() {
        return HerPrefs.navBarStyle() == HerPrefs.NAV_IOS26_GLASS;
    }

    public boolean isReady() {
        return initialized && widthHolder.getValue() > 4f;
    }

    public float getCenterX() {
        return centerXHolder.getValue();
    }

    public float getCenterY() {
        return currentCenterY;
    }

    public RectF getLensRect() {
        return lensRect;
    }

    public Path getDropletPath() {
        return dropletPath;
    }

    /**
     * Optical magnification inside the crystal droplet (1.08x at rest -> 1.28x when lifted/gliding).
     */
    public float getOpticalMagnification() {
        if (!isGlassStyle()) return 1f;
        return 1.07f + 0.21f * Math.max(0f, Math.min(1.1f, currentBoost));
    }

    /**
     * Subtle refraction parallax offset inside the droplet while sliding.
     */
    public float getRefractionShiftX() {
        if (!isGlassStyle()) return 0f;
        return -currentSignedVel * AndroidUtilities.dpf2(4.2f) * Math.max(0.2f, currentBoost);
    }

    public void onTouchDown() {
        if (!isEnabled()) return;
        touchDown = true;
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        animateBoost(isGlassStyle() ? 0.65f : 0.35f);
    }

    public void onTouchUpOrCancel() {
        touchDown = false;
        if (!dragging && !pagerTracking) {
            AndroidUtilities.cancelRunOnUIThread(settleRunnable);
            AndroidUtilities.runOnUIThread(settleRunnable, 160L);
        }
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
        if (initialized && tab != null && tab == lastTargetView
                && Math.abs(targetCenterX - cx) < 2f && Math.abs(targetWidth - w) < 2f) {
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
        if (travel > AndroidUtilities.dpf2(3f)) {
            float peak = isGlassStyle() ? Math.min(1.08f, 0.85f + travel / AndroidUtilities.dpf2(240f)) : 0.45f;
            pulseBoost(peak, 320L);
        }
        springX.animateToFinalPosition(cx);
        springW.animateToFinalPosition(w);
    }

    public void setPagerProgress(float cx, float w, float midSwipeFactor, boolean active) {
        if (!active) {
            if (pagerTracking) {
                pagerTracking = false;
                AndroidUtilities.cancelRunOnUIThread(settleRunnable);
                AndroidUtilities.runOnUIThread(settleRunnable, 120L);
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
        smoothVelocity = smoothVelocity * 0.58f + dx * 0.42f;
        prevCenterX = cx;
        targetCenterX = cx;
        targetWidth = w;
        springX.cancel();
        springW.cancel();
        centerXHolder.setValue(cx);
        widthHolder.setValue(w);
        stretchHolder.setValue(Math.max(-1.15f, Math.min(1.15f, smoothVelocity / AndroidUtilities.dpf2(14f))));
        animateBoost(isGlassStyle() ? Math.min(1.06f, 0.48f + midSwipeFactor * 0.62f) : midSwipeFactor * 0.4f);
        hostView.invalidate();
    }

    public void onDragStart(View selectedTab, float cx, float w) {
        dragging = true;
        pagerTracking = false;
        touchDown = true;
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
        animateBoost(isGlassStyle() ? 1.05f : 0.55f);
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
        touchDown = false;
        if (finalTab != null && w > 0f) {
            lastTargetView = finalTab;
            targetCenterX = cx;
            targetWidth = w;
            springX.animateToFinalPosition(cx);
            springW.animateToFinalPosition(w);
        }
        AndroidUtilities.cancelRunOnUIThread(settleRunnable);
        AndroidUtilities.runOnUIThread(settleRunnable, 190L);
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
            if (lastTargetView != null && lastTargetView != selectedTab) {
                animateTo(selectedTab, cx, w, true);
            } else {
                lastTargetView = selectedTab;
                snapTo(cx, w);
            }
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
     * Kept for backwards compatibility; prefer 3-pass drawBase -> clipPath -> drawOverGlass.
     */
    public float childOpticalScale(View child, float childCx) {
        return 1f;
    }

    public float childOpticalScale(View child) {
        return 1f;
    }

    public float childParallaxX(View child, float childCx) {
        return 0f;
    }

    public float childParallaxX(View child) {
        return 0f;
    }

    /**
     * Computes exact droplet geometry for the current frame.
     */
    public boolean prepareFrame(@NonNull ViewGroup host, int padTop, int padBottom) {
        if (!initialized || host.getHeight() <= 0) return false;
        float cx = centerXHolder.getValue();
        float w = widthHolder.getValue();
        if (w <= 4f) return false;

        final int style = HerPrefs.navBarStyle();
        if (style == HerPrefs.NAV_STOCK) return false;

        currentBoost = Math.max(0f, Math.min(1.12f, boostHolder.getValue()));
        currentStretch = Math.abs(stretchHolder.getValue());
        currentSignedVel = stretchHolder.getValue();

        final float baseHeight = Math.max(AndroidUtilities.dp(34), host.getHeight() - padTop - padBottom);
        currentCenterY = padTop + baseHeight * 0.5f;

        if (style == HerPrefs.NAV_M3_PILL || style == HerPrefs.NAV_MINIMAL_NO_PLAQUE) {
            boolean minimal = style == HerPrefs.NAV_MINIMAL_NO_PLAQUE;
            float extraX = AndroidUtilities.dpf2(3.5f * currentBoost + 6.0f * currentStretch);
            float extraY = AndroidUtilities.dpf2(minimal ? 1.5f * currentBoost : -1.0f + 2.0f * currentBoost);
            float halfW = (minimal ? Math.min(w * 0.86f, AndroidUtilities.dp(72)) : w) * 0.5f + extraX;
            float halfH = (minimal ? Math.min(baseHeight * 0.86f, AndroidUtilities.dp(38)) : baseHeight) * 0.5f + extraY;
            lensRect.set(cx - halfW, currentCenterY - halfH, cx + halfW, currentCenterY + halfH);
            currentCornerRadius = Math.min(lensRect.width(), lensRect.height()) * 0.5f;
        } else {
            // Bold liquid droplet: slightly proud of the track at rest (+2.5dp), dramatically swells
            // above & below the dock bar (+11.5dp) and stretches with liquid inertia during motion!
            float stretchX = AndroidUtilities.dpf2(10.5f * currentStretch * Math.max(0.35f, currentBoost));
            float squashY = AndroidUtilities.dpf2(2.4f * currentStretch * currentBoost);
            float bulgeX = AndroidUtilities.dpf2(2.5f + 7.5f * currentBoost) + stretchX;
            float bulgeY = AndroidUtilities.dpf2(2.8f + 10.5f * currentBoost) - squashY;

            // Keep droplet pleasantly round/capsule-like (not flat thin strip)
            float minOrbW = baseHeight + AndroidUtilities.dpf2(10f);
            float effW = Math.max(w * 0.94f, minOrbW);
            float halfW = effW * 0.5f + bulgeX;
            float halfH = baseHeight * 0.5f + bulgeY;

            lensRect.set(cx - halfW, currentCenterY - halfH, cx + halfW, currentCenterY + halfH);
            currentCornerRadius = Math.min(lensRect.width(), lensRect.height()) * 0.5f;
        }

        dropletPath.reset();
        dropletPath.addRoundRect(lensRect, currentCornerRadius, currentCornerRadius, Path.Direction.CW);
        return true;
    }

    /**
     * PASS 1: Draws behind tabs — dock crystal rim + lifted droplet shadow + liquid backdrop tint.
     */
    public void drawBase(@NonNull Canvas canvas, @NonNull ViewGroup host, int padTop, int padBottom) {
        if (!prepareFrame(host, padTop, padBottom)) return;

        final int style = HerPrefs.navBarStyle();
        if (style == HerPrefs.NAV_M3_PILL || style == HerPrefs.NAV_MINIMAL_NO_PLAQUE) {
            HerDesign.Palette pal = HerDesign.palette();
            boolean minimal = style == HerPrefs.NAV_MINIMAL_NO_PLAQUE;
            bodyPaint.setShader(null);
            bodyPaint.setColor(ColorUtils.setAlphaComponent(pal.textAccent, pal.dark ? (minimal ? 56 : 46) : (minimal ? 44 : 34)));
            canvas.drawRoundRect(lensRect, currentCornerRadius, currentCornerRadius, bodyPaint);
            return;
        }

        final boolean dark = HerTheme.isEffectiveDark();
        final HerTheme.TonalScheme scheme = HerTheme.scheme();

        // Subtle crystal bevel around the dock bar itself (matching the reference glass pill)
        if (padTop >= AndroidUtilities.dp(6)) {
            float inset = Math.max(AndroidUtilities.dp(3), padTop - AndroidUtilities.dp(4));
            dockRect.set(inset, inset, host.getWidth() - inset, host.getHeight() - inset);
            float dr = dockRect.height() * 0.5f;
            dockRimPaint.setStrokeWidth(AndroidUtilities.dpf2(1.1f));
            dockRimPaint.setShader(new LinearGradient(
                    dockRect.left, dockRect.top, dockRect.left, dockRect.bottom,
                    new int[]{
                            Color.argb(dark ? 115 : 210, 255, 255, 255),
                            Color.argb(dark ? 28 : 55, 255, 255, 255),
                            Color.argb(dark ? 80 : 140, 220, 238, 255)
                    },
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(dockRect, dr, dr, dockRimPaint);
        }

        // 1. Soft physical elevation shadow beneath the water droplet
        float shAlpha = dark ? (0.24f + 0.30f * currentBoost) : (0.10f + 0.16f * currentBoost);
        shadowRect.set(lensRect);
        shadowRect.offset(0f, AndroidUtilities.dpf2(2.0f + 3.0f * currentBoost));
        shadowRect.inset(-AndroidUtilities.dpf2(1.2f + 1.4f * currentBoost), -AndroidUtilities.dpf2(0.8f + 1.0f * currentBoost));
        shadowPaint.setColor(Color.argb((int) (255 * Math.min(0.55f, shAlpha)), 0, 0, 0));
        canvas.drawRoundRect(shadowRect, currentCornerRadius + AndroidUtilities.dpf2(1.5f), currentCornerRadius + AndroidUtilities.dpf2(1.5f), shadowPaint);

        // 2. Clean translucent liquid-glass core tint
        int glassTint = scheme.mono ? 0xFF1E2430 : scheme.primary;
        int baseGlass = dark
                ? ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFF141822, glassTint, scheme.mono ? 0.25f : 0.30f), (int) (72 + 58 * currentBoost))
                : ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFFFFFFFF, glassTint, 0.14f), (int) (198 + 26 * currentBoost));
        bodyPaint.setShader(null);
        bodyPaint.setColor(baseGlass);
        canvas.drawRoundRect(lensRect, currentCornerRadius, currentCornerRadius, bodyPaint);

        // 3. Luminous internal liquid glow (subtle crystal highlight)
        int coreTint = ColorUtils.blendARGB(scheme.mono ? 0xFF6FA8FF : scheme.primary, dark ? 0xFF66E5FF : 0xFF8BE8FF, 0.38f);
        float rad = Math.max(lensRect.width(), lensRect.height()) * 0.62f;
        glowPaint.setShader(new RadialGradient(
                lensRect.centerX(),
                lensRect.centerY() - lensRect.height() * 0.08f,
                Math.max(1f, rad),
                new int[]{
                        ColorUtils.setAlphaComponent(coreTint, (int) ((dark ? 48 : 48) + (dark ? 78 : 50) * currentBoost)),
                        ColorUtils.setAlphaComponent(coreTint, (int) ((dark ? 14 : 14) + (dark ? 32 : 22) * currentBoost)),
                        Color.TRANSPARENT
                },
                new float[]{0f, 0.56f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(lensRect, currentCornerRadius, currentCornerRadius, glowPaint);
    }

    /**
     * PASS 2 HELPER: Covers the unmagnified tab underneath inside the droplet clip
     * right before drawing the magnified refracted tab pass (so no double-vision ghosting!).
     */
    public void drawMagnifierBackdrop(@NonNull Canvas canvas) {
        if (!isGlassStyle() || !isReady()) return;
        final boolean dark = HerTheme.isEffectiveDark();
        final HerTheme.TonalScheme scheme = HerTheme.scheme();

        // Rich frosted glass well so the magnified icon inside pops cleanly with zero double-image
        int glassTint = scheme.mono ? 0xFF1B202B : scheme.primary;
        int well = dark
                ? ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFF12161F, glassTint, scheme.mono ? 0.20f : 0.24f), (int) (122 + 56 * currentBoost))
                : ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFFF6F9FF, glassTint, 0.12f), (int) (218 + 20 * currentBoost));
        bodyPaint.setShader(null);
        bodyPaint.setColor(well);
        canvas.drawRoundRect(lensRect, currentCornerRadius, currentCornerRadius, bodyPaint);

        // Soft glowing core right behind the magnified icon (just like the reference frames)
        int glowCol = ColorUtils.blendARGB(scheme.mono ? 0xFF6FA8FF : scheme.primary, 0xFF5CE6FF, 0.42f);
        float rad = Math.max(lensRect.width(), lensRect.height()) * 0.56f;
        glowPaint.setShader(new RadialGradient(
                lensRect.centerX(),
                lensRect.centerY() - lensRect.height() * 0.10f,
                Math.max(1f, rad),
                new int[]{
                        ColorUtils.setAlphaComponent(glowCol, (int) ((dark ? 58 : 48) + (dark ? 82 : 48) * currentBoost)),
                        Color.TRANSPARENT
                },
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(lensRect, currentCornerRadius, currentCornerRadius, glowPaint);
    }

    /**
     * PASS 3: Draws ON TOP of the magnified clipped tab — convex glass sheen,
     * lower caustic refraction crescent, Fresnel dispersion edges, and crisp crystal rim!
     */
    public void drawOverGlass(@NonNull Canvas canvas) {
        if (!isGlassStyle() || !isReady()) return;

        final boolean dark = HerTheme.isEffectiveDark();
        final int chromLvl = HerPrefs.glassChromaticLevel(); // 0=soft, 1=iPhone, 2=vivid
        final float boost = currentBoost;
        final float r = currentCornerRadius;

        // 1. Curved upper convex dome sheen + lower specular bounce
        int topA = Math.min(220, (int) ((dark ? 78 : 135) + (dark ? 72 : 65) * boost));
        int botA = Math.min(180, (int) ((dark ? 42 : 65) + (dark ? 68 : 60) * boost));
        sheenPaint.setShader(new LinearGradient(
                lensRect.left, lensRect.top,
                lensRect.left, lensRect.bottom,
                new int[]{
                        Color.argb(topA, 255, 255, 255),
                        Color.argb(topA / 4, 240, 250, 255),
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                        Color.argb(botA, 195, 238, 255)
                },
                new float[]{0f, 0.22f, 0.44f, 0.76f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(lensRect, r, r, sheenPaint);

        // 2. Signature luminous lower caustic crescent inside the water droplet
        innerRect.set(lensRect);
        innerRect.inset(AndroidUtilities.dpf2(1.4f), AndroidUtilities.dpf2(1.4f));
        float ir = Math.max(1f, r - AndroidUtilities.dpf2(1.4f));
        causticPaint.setShader(new LinearGradient(
                innerRect.left, innerRect.centerY() + innerRect.height() * 0.12f,
                innerRect.left, innerRect.bottom,
                Color.TRANSPARENT,
                Color.argb((int) ((dark ? 58 : 72) + (dark ? 78 : 68) * boost), 160, 232, 255),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(innerRect, ir, ir, causticPaint);

        // 3. Fresnel chromatic dispersion fringes along left/right curved bevels
        float chromMul = chromLvl == 0 ? 0.50f : (chromLvl == 2 ? 1.38f : 0.96f);
        float dispersionFactor = Math.min(1.1f, 0.28f + 0.82f * boost);
        float dir = currentSignedVel >= 0f ? 1f : -1f;
        float shiftX = AndroidUtilities.dpf2((0.8f + 1.15f * Math.max(boost, currentStretch)) * chromMul) * dir;
        float shiftY = AndroidUtilities.dpf2(0.55f * dispersionFactor);

        int cAlpha = Math.min(230, (int) (170 * dispersionFactor * chromMul));
        int wAlpha = Math.min(220, (int) (155 * dispersionFactor * chromMul));

        fringeRectA.set(lensRect);
        fringeRectA.offset(-shiftX, -shiftY);
        rimCyanPaint.setShader(new LinearGradient(
                fringeRectA.left, fringeRectA.top,
                fringeRectA.right, fringeRectA.bottom,
                new int[]{
                        Color.argb(cAlpha, 72, 236, 255),
                        Color.argb(cAlpha / 4, 130, 240, 255),
                        Color.argb((int) (cAlpha * 0.85f), 145, 190, 255)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        rimCyanPaint.setStrokeWidth(AndroidUtilities.dpf2(1.2f + 0.65f * boost));
        canvas.drawRoundRect(fringeRectA, r, r, rimCyanPaint);

        fringeRectB.set(lensRect);
        fringeRectB.offset(shiftX, shiftY);
        rimWarmPaint.setShader(new LinearGradient(
                fringeRectB.right, fringeRectB.top,
                fringeRectB.left, fringeRectB.bottom,
                new int[]{
                        Color.argb(wAlpha, 210, 150, 255),
                        Color.argb(wAlpha / 4, 255, 195, 225),
                        Color.argb((int) (wAlpha * 0.85f), 155, 135, 255)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        rimWarmPaint.setStrokeWidth(AndroidUtilities.dpf2(1.2f + 0.65f * boost));
        canvas.drawRoundRect(fringeRectB, r, r, rimWarmPaint);

        // 4. Razor-sharp gleaming white crystal bevel rim (defining look of the water droplet)
        int rimTopA = Math.min(255, (int) ((dark ? 215 : 245) + 40 * boost));
        int rimMidA = Math.min(210, (int) ((dark ? 95 : 135) + 75 * boost));
        int rimBotA = Math.min(250, (int) ((dark ? 185 : 220) + 55 * boost));
        rimWhitePaint.setShader(new LinearGradient(
                lensRect.left, lensRect.top,
                lensRect.left, lensRect.bottom,
                new int[]{
                        Color.argb(rimTopA, 255, 255, 255),
                        Color.argb(rimMidA, 240, 248, 255),
                        Color.argb(rimBotA, 255, 255, 255)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        rimWhitePaint.setStrokeWidth(AndroidUtilities.dpf2(1.55f + 0.55f * boost));
        canvas.drawRoundRect(lensRect, r, r, rimWhitePaint);
    }

    /**
     * Convenience single-pass fallback (not used by MainTabsLayout / MiniGlassDock which use 3-pass).
     */
    public void draw(@NonNull Canvas canvas, @NonNull ViewGroup host, int padTop, int padBottom) {
        drawBase(canvas, host, padTop, padBottom);
        drawOverGlass(canvas);
    }
}
