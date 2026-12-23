/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/**
 * HerMax Material You 3 Duotone design primitives, 28 vector badge glyphs,
 * 4 crest silhouettes (Scallop / Shield / Hex / Diamond), and spring widgets.
 */
public final class HerDesign {

    // --- Crest Shapes ---
    public static final int CREST_SCALLOP = 0;
    public static final int CREST_SHIELD = 1;
    public static final int CREST_HEX = 2;
    public static final int CREST_DIAMOND = 3;

    // --- Vector Badge Glyphs ---
    public static final int GLYPH_H = 0;
    public static final int GLYPH_DEV = 1;
    public static final int GLYPH_VERIFIED = 2;
    public static final int GLYPH_FLAME = 3;
    public static final int GLYPH_MUSIC = 4;
    public static final int GLYPH_KITTY = 5;
    public static final int GLYPH_STAR = 6;
    public static final int GLYPH_HEART = 7;          // Supporter
    public static final int GLYPH_CROWN = 8;          // Creator / Friend
    public static final int GLYPH_DIAMOND = 9;        // Patron / VIP
    public static final int GLYPH_SHIELD_CHECK = 10;  // Official channel/group
    public static final int GLYPH_SHIELD = 11;        // Moderator
    public static final int GLYPH_KITTY_HEART = 12;   // Donor Cat
    public static final int GLYPH_PAW = 13;           // Paw
    public static final int GLYPH_HEADPHONES = 14;    // DJ / Vibe
    public static final int GLYPH_BOLT = 15;          // Turbo Lightning
    public static final int GLYPH_GHOST = 16;         // Ghost / Anti-Delete
    public static final int GLYPH_MOON = 17;          // Night Coder
    public static final int GLYPH_COFFEE = 18;        // Coffee
    public static final int GLYPH_SPARKLES = 19;      // Sparkles
    public static final int GLYPH_ROCKET = 20;        // Rocket
    public static final int GLYPH_BOT = 21;           // Bot
    public static final int GLYPH_MEGAPHONE = 22;     // Channel
    public static final int GLYPH_INFINITY = 23;      // Partner
    public static final int GLYPH_FLAG = 24;          // OG Pioneer
    public static final int GLYPH_FLASK = 25;         // Beta Tester
    public static final int GLYPH_PLANE = 26;         // HerGram Paper Plane

    public static final class Palette {
        public final boolean dark;
        public final int bg;
        public final int surface;
        public final int surfaceAlt;
        public final int accent;
        public final int accentDim;
        public final int textAccent;
        public final int onAccent;
        public final int ink;
        public final int inkMuted;
        public final int outline;
        public final int container;
        public final int onContainer;

        Palette(boolean dark, int bg, int surface, int surfaceAlt, int accent, int accentDim, int textAccent, int onAccent,
                int ink, int inkMuted, int outline, int container, int onContainer) {
            this.dark = dark;
            this.bg = bg;
            this.surface = surface;
            this.surfaceAlt = surfaceAlt;
            this.accent = accent;
            this.accentDim = accentDim;
            this.textAccent = textAccent;
            this.onAccent = onAccent;
            this.ink = ink;
            this.inkMuted = inkMuted;
            this.outline = outline;
            this.container = container;
            this.onContainer = onContainer;
        }
    }

    private HerDesign() {
    }

    /**
     * Dynamically derives the active Material You 3 tonal palette from the user's chosen seed & mode.
     */
    public static Palette palette() {
        HerTheme.TonalScheme s = HerTheme.scheme();
        return new Palette(
                s.dark,
                s.bg,
                s.surface,
                s.surfaceHigh,
                s.primary,
                s.primaryContainer,
                s.textAccent,
                s.onPrimary,
                s.ink,
                s.inkMuted,
                s.outline,
                s.primaryContainer,
                s.onPrimaryContainer
        );
    }

    public static GradientDrawable squircle(int color, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadius(AndroidUtilities.dp(radiusDp));
        return gd;
    }

    public static GradientDrawable squircleGradient(int c1, int c2, float radiusDp) {
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(AndroidUtilities.dp(radiusDp));
        return gd;
    }

    public static GradientDrawable pill(int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadius(AndroidUtilities.dp(999));
        if (HerTheme.isEffectiveDark() && androidx.core.graphics.ColorUtils.calculateLuminance(color) < 0.22) {
            gd.setStroke(Math.max(1, AndroidUtilities.dp(1)), android.graphics.Color.argb(56, 255, 255, 255));
        }
        return gd;
    }

    public static GradientDrawable outlineSquircle(int fillColor, int strokeColor, float strokeDp, float radiusDp) {
        GradientDrawable gd = squircle(fillColor, radiusDp);
        gd.setStroke(Math.max(1, AndroidUtilities.dp(strokeDp)), strokeColor);
        return gd;
    }

    /**
     * Builds a crisp, unmistakable Material You 3 Expressive scalloped wave silhouette.
     */
    public static Path buildScallopPath(float cx, float cy, float radius, int lobes) {
        return buildWavePath(cx, cy, radius, lobes, lobes <= 4 ? 0.18f : (lobes <= 9 ? 0.14f : 0.115f));
    }

    /**
     * Parametric Material You 3 expressive wave / cookie / clover / flower silhouette.
     */
    public static Path buildWavePath(float cx, float cy, float radius, int lobes, float amp) {
        Path path = new Path();
        final int steps = Math.max(96, lobes * 14);
        final float base = 1.0f - amp;
        final double phase = (lobes == 4) ? (Math.PI / 4.0) : (-Math.PI / 2.0);
        for (int i = 0; i <= steps; i++) {
            double theta = (Math.PI * 2.0 * i) / steps;
            double r = radius * (base + amp * Math.cos(lobes * (theta - phase)));
            float x = cx + (float) (r * Math.cos(theta));
            float y = cy + (float) (r * Math.sin(theta));
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }

    /**
     * Material You 3 Arch silhouette (semicircular dome top + rounded squircle base).
     */
    public static Path buildArchPath(float cx, float cy, float rx, float ry) {
        Path path = new Path();
        float left = cx - rx;
        float top = cy - ry;
        float right = cx + rx;
        float bottom = cy + ry;
        float botR = Math.min(rx, ry) * 0.34f;
        float[] radii = {rx, ry, rx, ry, botR, botR, botR, botR};
        path.addRoundRect(new RectF(left, top, right, bottom), radii, Path.Direction.CW);
        return path;
    }

    /**
     * Smooth Material You 3 soft-burst 10-point silhouette.
     */
    public static Path buildSoftBurstPath(float cx, float cy, float radius) {
        Path path = new Path();
        final int lobes = 10;
        final int steps = 140;
        for (int i = 0; i <= steps; i++) {
            double theta = (Math.PI * 2.0 * i) / steps;
            double wave = Math.cos(lobes * theta);
            double shaped = Math.signum(wave) * Math.pow(Math.abs(wave), 0.72);
            double r = radius * (0.85 + 0.15 * shaped);
            float x = cx + (float) (r * Math.cos(theta));
            float y = cy + (float) (r * Math.sin(theta));
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }

    public static Path buildShieldPath(float cx, float cy, float radius) {
        Path path = new Path();
        float w = radius * 0.88f;
        float top = cy - radius * 0.92f;
        float mid = cy + radius * 0.12f;
        float bot = cy + radius * 0.98f;
        path.moveTo(cx, top);
        path.cubicTo(cx + w * 0.55f, top, cx + w, top + radius * 0.12f, cx + w, top + radius * 0.30f);
        path.lineTo(cx + w * 0.94f, mid);
        path.cubicTo(cx + w * 0.84f, cy + radius * 0.65f, cx + w * 0.36f, bot - radius * 0.08f, cx, bot);
        path.cubicTo(cx - w * 0.36f, bot - radius * 0.08f, cx - w * 0.84f, cy + radius * 0.65f, cx - w * 0.94f, mid);
        path.lineTo(cx - w, top + radius * 0.30f);
        path.cubicTo(cx - w, top + radius * 0.12f, cx - w * 0.55f, top, cx, top);
        path.close();
        return path;
    }

    public static Path buildRoundedPolygonPath(float cx, float cy, float radius, int sides, float startAngleRad) {
        Path path = new Path();
        int steps = sides * 8;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double seg = t * sides;
            int idx = (int) Math.floor(seg) % sides;
            double frac = seg - Math.floor(seg);
            double a0 = startAngleRad + (Math.PI * 2.0 * idx) / sides;
            double a1 = startAngleRad + (Math.PI * 2.0 * ((idx + 1) % sides)) / sides;
            double smooth = 0.5 - 0.5 * Math.cos(Math.PI * frac);
            float x0 = cx + (float) (Math.cos(a0) * radius);
            float y0 = cy + (float) (Math.sin(a0) * radius);
            float x1 = cx + (float) (Math.cos(a1) * radius);
            float y1 = cy + (float) (Math.sin(a1) * radius);
            float px = x0 + (float) ((x1 - x0) * smooth);
            float py = y0 + (float) ((y1 - y0) * smooth);
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.close();
        return path;
    }

    /**
     * Scalloped / Shield / Hex / Diamond crest drawable with duotone vector glyph and optional gradient fill.
     */
    public static final class ScallopCrestDrawable extends Drawable {

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint detailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bgPath = new Path();
        private final Path glyphPath = new Path();
        private final RectF box = new RectF();
        private final int glyph;
        private final int crestShape;
        private int bgColor1;
        private int bgColor2;
        private int intrinsicPx = AndroidUtilities.dp(20);

        public ScallopCrestDrawable(int bgColor, int fgColor, int glyph) {
            this(bgColor, 0, fgColor, glyph, CREST_SCALLOP);
        }

        public ScallopCrestDrawable(int bgColor1, int bgColor2, int fgColor, int glyph, int crestShape) {
            this.bgColor1 = bgColor1;
            this.bgColor2 = bgColor2;
            this.glyph = glyph;
            this.crestShape = crestShape;
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(bgColor1);
            glyphPaint.setColor(fgColor);
            glyphPaint.setStyle(Paint.Style.FILL);
            strokePaint.setColor(fgColor);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            detailPaint.setColor(bgColor1);
            detailPaint.setStyle(Paint.Style.FILL);
        }

        public void setSizePx(int px) {
            this.intrinsicPx = px;
        }

        public void setColors(int bgColor, int fgColor) {
            setColors(bgColor, 0, fgColor);
        }

        public void setColors(int c1, int c2, int fgColor) {
            this.bgColor1 = c1;
            this.bgColor2 = c2;
            fillPaint.setColor(c1);
            fillPaint.setShader(null);
            glyphPaint.setColor(fgColor);
            strokePaint.setColor(fgColor);
            detailPaint.setColor(c1);
            Rect b = getBounds();
            if (!b.isEmpty() && c2 != 0 && c2 != c1) {
                fillPaint.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom, c1, c2, Shader.TileMode.CLAMP));
            }
            invalidateSelf();
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicPx;
        }

        @Override
        protected void onBoundsChange(@NonNull Rect bounds) {
            super.onBoundsChange(bounds);
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float rad = Math.min(bounds.width(), bounds.height()) * 0.48f;
            if (bgColor2 != 0 && bgColor2 != bgColor1) {
                fillPaint.setShader(new LinearGradient(bounds.left, bounds.top, bounds.right, bounds.bottom, bgColor1, bgColor2, Shader.TileMode.CLAMP));
            } else {
                fillPaint.setShader(null);
            }
            switch (crestShape) {
                case CREST_SHIELD:
                    bgPath.set(buildShieldPath(cx, cy, rad));
                    break;
                case CREST_HEX:
                    bgPath.set(buildRoundedPolygonPath(cx, cy, rad * 0.98f, 6, (float) (-Math.PI / 2.0)));
                    break;
                case CREST_DIAMOND:
                    bgPath.set(buildRoundedPolygonPath(cx, cy, rad * 1.02f, 4, (float) (-Math.PI / 2.0)));
                    break;
                case CREST_SCALLOP:
                default:
                    bgPath.set(buildScallopPath(cx, cy, rad, 12));
                    break;
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            if (bgPath.isEmpty()) onBoundsChange(b);

            canvas.drawPath(bgPath, fillPaint);

            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float unit = Math.min(b.width(), b.height()) * 0.5f;

            switch (glyph) {
                case GLYPH_VERIFIED: {
                    strokePaint.setStrokeWidth(Math.max(1.6f, unit * 0.22f));
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.32f, cy + unit * 0.02f);
                    glyphPath.lineTo(cx - unit * 0.08f, cy + unit * 0.26f);
                    glyphPath.lineTo(cx + unit * 0.36f, cy - unit * 0.22f);
                    canvas.drawPath(glyphPath, strokePaint);
                    break;
                }
                case GLYPH_SHIELD_CHECK: {
                    strokePaint.setStrokeWidth(Math.max(1.4f, unit * 0.16f));
                    glyphPath.reset();
                    glyphPath.moveTo(cx, cy - unit * 0.44f);
                    glyphPath.lineTo(cx + unit * 0.34f, cy - unit * 0.28f);
                    glyphPath.lineTo(cx + unit * 0.28f, cy + unit * 0.10f);
                    glyphPath.cubicTo(cx + unit * 0.20f, cy + unit * 0.32f, cx + unit * 0.06f, cy + unit * 0.42f, cx, cy + unit * 0.46f);
                    glyphPath.cubicTo(cx - unit * 0.06f, cy + unit * 0.42f, cx - unit * 0.20f, cy + unit * 0.32f, cx - unit * 0.28f, cy + unit * 0.10f);
                    glyphPath.lineTo(cx - unit * 0.34f, cy - unit * 0.28f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, strokePaint);
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.15f, cy + unit * 0.01f);
                    glyphPath.lineTo(cx - unit * 0.02f, cy + unit * 0.15f);
                    glyphPath.lineTo(cx + unit * 0.18f, cy - unit * 0.12f);
                    canvas.drawPath(glyphPath, strokePaint);
                    break;
                }
                case GLYPH_SHIELD: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx, cy - unit * 0.44f);
                    glyphPath.lineTo(cx + unit * 0.36f, cy - unit * 0.26f);
                    glyphPath.lineTo(cx + unit * 0.30f, cy + unit * 0.08f);
                    glyphPath.cubicTo(cx + unit * 0.22f, cy + unit * 0.32f, cx + unit * 0.08f, cy + unit * 0.42f, cx, cy + unit * 0.46f);
                    glyphPath.cubicTo(cx - unit * 0.08f, cy + unit * 0.42f, cx - unit * 0.22f, cy + unit * 0.32f, cx - unit * 0.30f, cy + unit * 0.08f);
                    glyphPath.lineTo(cx - unit * 0.36f, cy - unit * 0.26f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_DEV: {
                    strokePaint.setStrokeWidth(Math.max(1.5f, unit * 0.18f));
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.14f, cy - unit * 0.24f);
                    glyphPath.lineTo(cx - unit * 0.36f, cy);
                    glyphPath.lineTo(cx - unit * 0.14f, cy + unit * 0.24f);
                    glyphPath.moveTo(cx + unit * 0.14f, cy - unit * 0.24f);
                    glyphPath.lineTo(cx + unit * 0.36f, cy);
                    glyphPath.lineTo(cx + unit * 0.14f, cy + unit * 0.24f);
                    canvas.drawPath(glyphPath, strokePaint);
                    break;
                }
                case GLYPH_HEART: {
                    drawHeart(canvas, cx, cy, unit * 0.92f, glyphPaint);
                    break;
                }
                case GLYPH_CROWN: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.40f, cy + unit * 0.26f);
                    glyphPath.lineTo(cx - unit * 0.44f, cy - unit * 0.18f);
                    glyphPath.lineTo(cx - unit * 0.18f, cy + unit * 0.02f);
                    glyphPath.lineTo(cx, cy - unit * 0.32f);
                    glyphPath.lineTo(cx + unit * 0.18f, cy + unit * 0.02f);
                    glyphPath.lineTo(cx + unit * 0.44f, cy - unit * 0.18f);
                    glyphPath.lineTo(cx + unit * 0.40f, cy + unit * 0.26f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    box.set(cx - unit * 0.38f, cy + unit * 0.31f, cx + unit * 0.38f, cy + unit * 0.41f);
                    canvas.drawRoundRect(box, unit * 0.05f, unit * 0.05f, glyphPaint);
                    break;
                }
                case GLYPH_DIAMOND: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.24f, cy - unit * 0.30f);
                    glyphPath.lineTo(cx + unit * 0.24f, cy - unit * 0.30f);
                    glyphPath.lineTo(cx + unit * 0.44f, cy - unit * 0.04f);
                    glyphPath.lineTo(cx, cy + unit * 0.42f);
                    glyphPath.lineTo(cx - unit * 0.44f, cy - unit * 0.04f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_FLAME: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx, cy - unit * 0.44f);
                    glyphPath.cubicTo(cx + unit * 0.38f, cy - unit * 0.06f, cx + unit * 0.34f, cy + unit * 0.42f, cx, cy + unit * 0.42f);
                    glyphPath.cubicTo(cx - unit * 0.34f, cy + unit * 0.42f, cx - unit * 0.38f, cy - unit * 0.06f, cx, cy - unit * 0.44f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_MUSIC: {
                    strokePaint.setStrokeWidth(Math.max(1.6f, unit * 0.18f));
                    canvas.drawCircle(cx - unit * 0.10f, cy + unit * 0.22f, unit * 0.15f, glyphPaint);
                    glyphPath.reset();
                    glyphPath.moveTo(cx + unit * 0.03f, cy + unit * 0.22f);
                    glyphPath.lineTo(cx + unit * 0.03f, cy - unit * 0.30f);
                    glyphPath.lineTo(cx + unit * 0.30f, cy - unit * 0.20f);
                    canvas.drawPath(glyphPath, strokePaint);
                    break;
                }
                case GLYPH_HEADPHONES: {
                    strokePaint.setStrokeWidth(Math.max(1.5f, unit * 0.16f));
                    box.set(cx - unit * 0.36f, cy - unit * 0.34f, cx + unit * 0.36f, cy + unit * 0.38f);
                    canvas.drawArc(box, 180f, 180f, false, strokePaint);
                    box.set(cx - unit * 0.44f, cy + unit * 0.02f, cx - unit * 0.22f, cy + unit * 0.34f);
                    canvas.drawRoundRect(box, unit * 0.10f, unit * 0.10f, glyphPaint);
                    box.set(cx + unit * 0.22f, cy + unit * 0.02f, cx + unit * 0.44f, cy + unit * 0.34f);
                    canvas.drawRoundRect(box, unit * 0.10f, unit * 0.10f, glyphPaint);
                    break;
                }
                case GLYPH_KITTY: {
                    drawKitty(canvas, cx, cy, unit, glyphPaint);
                    break;
                }
                case GLYPH_KITTY_HEART: {
                    drawKitty(canvas, cx, cy, unit, glyphPaint);
                    drawHeart(canvas, cx, cy + unit * 0.11f, unit * 0.40f, detailPaint);
                    break;
                }
                case GLYPH_PAW: {
                    canvas.drawCircle(cx, cy + unit * 0.18f, unit * 0.20f, glyphPaint);
                    canvas.drawCircle(cx - unit * 0.26f, cy - unit * 0.06f, unit * 0.10f, glyphPaint);
                    canvas.drawCircle(cx - unit * 0.10f, cy - unit * 0.26f, unit * 0.10f, glyphPaint);
                    canvas.drawCircle(cx + unit * 0.10f, cy - unit * 0.26f, unit * 0.10f, glyphPaint);
                    canvas.drawCircle(cx + unit * 0.26f, cy - unit * 0.06f, unit * 0.10f, glyphPaint);
                    break;
                }
                case GLYPH_STAR: {
                    drawStar(canvas, cx, cy, 8, unit * 0.44f, unit * 0.17f, glyphPaint);
                    break;
                }
                case GLYPH_SPARKLES: {
                    drawStar(canvas, cx - unit * 0.10f, cy + unit * 0.06f, 4, unit * 0.34f, unit * 0.11f, glyphPaint);
                    drawStar(canvas, cx + unit * 0.24f, cy - unit * 0.24f, 4, unit * 0.18f, unit * 0.06f, glyphPaint);
                    break;
                }
                case GLYPH_BOLT: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx + unit * 0.08f, cy - unit * 0.44f);
                    glyphPath.lineTo(cx - unit * 0.28f, cy + unit * 0.04f);
                    glyphPath.lineTo(cx - unit * 0.02f, cy + unit * 0.04f);
                    glyphPath.lineTo(cx - unit * 0.12f, cy + unit * 0.44f);
                    glyphPath.lineTo(cx + unit * 0.28f, cy - unit * 0.04f);
                    glyphPath.lineTo(cx + unit * 0.02f, cy - unit * 0.04f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_GHOST: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.30f, cy + unit * 0.36f);
                    glyphPath.lineTo(cx - unit * 0.30f, cy - unit * 0.04f);
                    glyphPath.cubicTo(cx - unit * 0.30f, cy - unit * 0.44f, cx + unit * 0.30f, cy - unit * 0.44f, cx + unit * 0.30f, cy - unit * 0.04f);
                    glyphPath.lineTo(cx + unit * 0.30f, cy + unit * 0.36f);
                    glyphPath.lineTo(cx + unit * 0.12f, cy + unit * 0.22f);
                    glyphPath.lineTo(cx, cy + unit * 0.36f);
                    glyphPath.lineTo(cx - unit * 0.12f, cy + unit * 0.22f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    canvas.drawCircle(cx - unit * 0.11f, cy - unit * 0.06f, unit * 0.06f, detailPaint);
                    canvas.drawCircle(cx + unit * 0.11f, cy - unit * 0.06f, unit * 0.06f, detailPaint);
                    break;
                }
                case GLYPH_MOON: {
                    glyphPath.reset();
                    glyphPath.addCircle(cx - unit * 0.04f, cy, unit * 0.36f, Path.Direction.CW);
                    Path cut = new Path();
                    cut.addCircle(cx + unit * 0.16f, cy - unit * 0.10f, unit * 0.28f, Path.Direction.CW);
                    glyphPath.op(cut, Path.Op.DIFFERENCE);
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_COFFEE: {
                    box.set(cx - unit * 0.30f, cy - unit * 0.10f, cx + unit * 0.20f, cy + unit * 0.34f);
                    canvas.drawRoundRect(box, unit * 0.08f, unit * 0.14f, glyphPaint);
                    strokePaint.setStrokeWidth(Math.max(1.3f, unit * 0.12f));
                    box.set(cx + unit * 0.14f, cy - unit * 0.04f, cx + unit * 0.36f, cy + unit * 0.22f);
                    canvas.drawArc(box, -90f, 180f, false, strokePaint);
                    canvas.drawLine(cx - unit * 0.12f, cy - unit * 0.22f, cx - unit * 0.12f, cy - unit * 0.36f, strokePaint);
                    canvas.drawLine(cx + unit * 0.06f, cy - unit * 0.22f, cx + unit * 0.06f, cy - unit * 0.40f, strokePaint);
                    break;
                }
                case GLYPH_ROCKET: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx, cy - unit * 0.44f);
                    glyphPath.cubicTo(cx + unit * 0.28f, cy - unit * 0.18f, cx + unit * 0.24f, cy + unit * 0.16f, cx + unit * 0.12f, cy + unit * 0.30f);
                    glyphPath.lineTo(cx - unit * 0.12f, cy + unit * 0.30f);
                    glyphPath.cubicTo(cx - unit * 0.24f, cy + unit * 0.16f, cx - unit * 0.28f, cy - unit * 0.18f, cx, cy - unit * 0.44f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    canvas.drawCircle(cx, cy - unit * 0.06f, unit * 0.09f, detailPaint);
                    break;
                }
                case GLYPH_BOT: {
                    strokePaint.setStrokeWidth(Math.max(1.3f, unit * 0.13f));
                    canvas.drawLine(cx, cy - unit * 0.20f, cx, cy - unit * 0.36f, strokePaint);
                    canvas.drawCircle(cx, cy - unit * 0.40f, unit * 0.07f, glyphPaint);
                    box.set(cx - unit * 0.36f, cy - unit * 0.20f, cx + unit * 0.36f, cy + unit * 0.32f);
                    canvas.drawRoundRect(box, unit * 0.16f, unit * 0.16f, glyphPaint);
                    canvas.drawCircle(cx - unit * 0.13f, cy + unit * 0.04f, unit * 0.07f, detailPaint);
                    canvas.drawCircle(cx + unit * 0.13f, cy + unit * 0.04f, unit * 0.07f, detailPaint);
                    break;
                }
                case GLYPH_MEGAPHONE: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.34f, cy - unit * 0.06f);
                    glyphPath.lineTo(cx + unit * 0.28f, cy - unit * 0.34f);
                    glyphPath.lineTo(cx + unit * 0.28f, cy + unit * 0.28f);
                    glyphPath.lineTo(cx - unit * 0.34f, cy + unit * 0.08f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    box.set(cx - unit * 0.22f, cy + unit * 0.08f, cx - unit * 0.06f, cy + unit * 0.36f);
                    canvas.drawRoundRect(box, unit * 0.06f, unit * 0.06f, glyphPaint);
                    break;
                }
                case GLYPH_INFINITY: {
                    strokePaint.setStrokeWidth(Math.max(1.4f, unit * 0.16f));
                    canvas.drawCircle(cx - unit * 0.20f, cy, unit * 0.18f, strokePaint);
                    canvas.drawCircle(cx + unit * 0.20f, cy, unit * 0.18f, strokePaint);
                    break;
                }
                case GLYPH_FLAG: {
                    strokePaint.setStrokeWidth(Math.max(1.4f, unit * 0.15f));
                    canvas.drawLine(cx - unit * 0.22f, cy - unit * 0.38f, cx - unit * 0.22f, cy + unit * 0.40f, strokePaint);
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.18f, cy - unit * 0.36f);
                    glyphPath.lineTo(cx + unit * 0.34f, cy - unit * 0.18f);
                    glyphPath.lineTo(cx - unit * 0.18f, cy + unit * 0.06f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_FLASK: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.10f, cy - unit * 0.38f);
                    glyphPath.lineTo(cx + unit * 0.10f, cy - unit * 0.38f);
                    glyphPath.lineTo(cx + unit * 0.10f, cy - unit * 0.14f);
                    glyphPath.lineTo(cx + unit * 0.36f, cy + unit * 0.34f);
                    glyphPath.lineTo(cx - unit * 0.36f, cy + unit * 0.34f);
                    glyphPath.lineTo(cx - unit * 0.10f, cy - unit * 0.14f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_PLANE: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx + unit * 0.399f, cy - unit * 0.399f);
                    glyphPath.lineTo(cx - unit * 0.430f, cy - unit * 0.087f);
                    glyphPath.cubicTo(cx - unit * 0.464f, cy - unit * 0.075f, cx - unit * 0.461f, cy - unit * 0.025f, cx - unit * 0.427f, cy - unit * 0.016f);
                    glyphPath.lineTo(cx - unit * 0.090f, cy + unit * 0.090f);
                    glyphPath.lineTo(cx + unit * 0.016f, cy + unit * 0.427f);
                    glyphPath.cubicTo(cx + unit * 0.025f, cy + unit * 0.461f, cx + unit * 0.075f, cy + unit * 0.464f, cx + unit * 0.087f, cy + unit * 0.430f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_H:
                default: {
                    float barW = unit * 0.19f;
                    float h = unit * 0.68f;
                    float leftX = cx - unit * 0.26f;
                    float rightX = cx + unit * 0.26f;
                    float topY = cy - h * 0.5f;
                    float botY = cy + h * 0.5f;
                    float r = barW * 0.4f;
                    box.set(leftX - barW * 0.5f, topY, leftX + barW * 0.5f, botY);
                    canvas.drawRoundRect(box, r, r, glyphPaint);
                    box.set(rightX - barW * 0.5f, topY, rightX + barW * 0.5f, botY);
                    canvas.drawRoundRect(box, r, r, glyphPaint);
                    box.set(leftX - barW * 0.2f, cy - barW * 0.42f, rightX + barW * 0.2f, cy + barW * 0.42f);
                    canvas.drawRoundRect(box, r, r, glyphPaint);
                    break;
                }
            }
        }

        private void drawHeart(Canvas canvas, float cx, float cy, float size, Paint paint) {
            glyphPath.reset();
            glyphPath.moveTo(cx, cy + size * 0.40f);
            glyphPath.cubicTo(cx - size * 0.54f, cy + size * 0.08f, cx - size * 0.52f, cy - size * 0.42f, cx, cy - size * 0.14f);
            glyphPath.cubicTo(cx + size * 0.52f, cy - size * 0.42f, cx + size * 0.54f, cy + size * 0.08f, cx, cy + size * 0.40f);
            glyphPath.close();
            canvas.drawPath(glyphPath, paint);
        }

        private void drawKitty(Canvas canvas, float cx, float cy, float unit, Paint paint) {
            glyphPath.reset();
            glyphPath.moveTo(cx - unit * 0.34f, cy + unit * 0.20f);
            glyphPath.lineTo(cx - unit * 0.34f, cy - unit * 0.30f);
            glyphPath.lineTo(cx - unit * 0.12f, cy - unit * 0.10f);
            glyphPath.lineTo(cx + unit * 0.12f, cy - unit * 0.10f);
            glyphPath.lineTo(cx + unit * 0.34f, cy - unit * 0.30f);
            glyphPath.lineTo(cx + unit * 0.34f, cy + unit * 0.20f);
            glyphPath.cubicTo(cx + unit * 0.24f, cy + unit * 0.38f, cx - unit * 0.24f, cy + unit * 0.38f, cx - unit * 0.34f, cy + unit * 0.20f);
            glyphPath.close();
            canvas.drawPath(glyphPath, paint);
        }

        private void drawStar(Canvas canvas, float cx, float cy, int pts, float outerR, float innerR, Paint paint) {
            glyphPath.reset();
            int total = pts * 2;
            for (int i = 0; i < total; i++) {
                double ang = (Math.PI * 2.0 * i) / total - Math.PI / 2.0;
                float rad = (i % 2 == 0) ? outerR : innerR;
                float px = cx + (float) (Math.cos(ang) * rad);
                float py = cy + (float) (Math.sin(ang) * rad);
                if (i == 0) glyphPath.moveTo(px, py);
                else glyphPath.lineTo(px, py);
            }
            glyphPath.close();
            canvas.drawPath(glyphPath, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            glyphPaint.setAlpha(alpha);
            strokePaint.setAlpha(alpha);
            detailPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            glyphPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
            detailPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Spring-animated scalloped H emblem view for Studio headers and onboarding dialogs.
     */
    public static final class EmblemView extends View {

        private final ScallopCrestDrawable crest;
        private float angleDeg;
        private ValueAnimator spinAnim;

        public EmblemView(Context context, int bgColor, int fgColor, int glyph) {
            this(context, bgColor, 0, fgColor, glyph, CREST_SCALLOP);
        }

        public EmblemView(Context context, int bgColor1, int bgColor2, int fgColor, int glyph, int crestShape) {
            super(context);
            this.crest = new ScallopCrestDrawable(bgColor1, bgColor2, fgColor, glyph, crestShape);
        }

        public void setColors(int bgColor, int fgColor) {
            crest.setColors(bgColor, fgColor);
            invalidate();
        }

        public void spin(float delta) {
            if (spinAnim != null) {
                spinAnim.cancel();
            }
            float start = angleDeg;
            spinAnim = ValueAnimator.ofFloat(start, start + delta);
            spinAnim.setDuration(720);
            spinAnim.setInterpolator(new OvershootInterpolator(1.25f));
            spinAnim.addUpdateListener(anim -> {
                angleDeg = (Float) anim.getAnimatedValue();
                invalidate();
            });
            spinAnim.start();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            crest.setBounds(0, 0, w, h);
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            canvas.save();
            canvas.rotate(angleDeg, getWidth() * 0.5f, getHeight() * 0.5f);
            crest.draw(canvas);
            canvas.restore();
        }
    }
}
