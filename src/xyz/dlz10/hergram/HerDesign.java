/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/**
 * HerMax Material You 3 Duotone design primitives, scalloped emblem paths, and spring widgets.
 */
public final class HerDesign {

    public static final int GLYPH_H = 0;
    public static final int GLYPH_DEV = 1;
    public static final int GLYPH_VERIFIED = 2;
    public static final int GLYPH_FLAME = 3;
    public static final int GLYPH_MUSIC = 4;
    public static final int GLYPH_KITTY = 5;
    public static final int GLYPH_STAR = 6;

    public static final class Palette {
        public final boolean dark;
        public final int bg;
        public final int surface;
        public final int surfaceAlt;
        public final int accent;
        public final int accentDim;
        public final int onAccent;
        public final int ink;
        public final int inkMuted;

        Palette(boolean dark, int bg, int surface, int surfaceAlt, int accent, int accentDim, int onAccent, int ink, int inkMuted) {
            this.dark = dark;
            this.bg = bg;
            this.surface = surface;
            this.surfaceAlt = surfaceAlt;
            this.accent = accent;
            this.accentDim = accentDim;
            this.onAccent = onAccent;
            this.ink = ink;
            this.inkMuted = inkMuted;
        }
    }

    private static final Palette DARK = new Palette(
            true,
            0xFF110E19,
            0xFF1C172B,
            0xFF29213D,
            0xFFD0BCFF,
            0xFF633FA8,
            0xFF381E72,
            0xFFF2EDFF,
            0xFFB4A9CD
    );

    private static final Palette LIGHT = new Palette(
            false,
            0xFFF8F4FF,
            0xFFEEE6FF,
            0xFFE2D4FF,
            0xFF633FA8,
            0xFFD0BCFF,
            0xFFFFFFFF,
            0xFF1D1431,
            0xFF5D4F7A
    );

    private HerDesign() {
    }

    public static Palette palette() {
        return Theme.isCurrentThemeDark() ? DARK : LIGHT;
    }

    public static GradientDrawable squircle(int color, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadius(AndroidUtilities.dp(radiusDp));
        return gd;
    }

    public static GradientDrawable pill(int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(color);
        gd.setCornerRadius(AndroidUtilities.dp(999));
        return gd;
    }

    public static GradientDrawable outlineSquircle(int fillColor, int strokeColor, float strokeDp, float radiusDp) {
        GradientDrawable gd = squircle(fillColor, radiusDp);
        gd.setStroke(Math.max(1, AndroidUtilities.dp(strokeDp)), strokeColor);
        return gd;
    }

    /**
     * Builds a smooth 12-lobe scalloped silhouette centered at (cx, cy).
     */
    public static Path buildScallopPath(float cx, float cy, float radius, int lobes) {
        Path path = new Path();
        final int steps = 96;
        for (int i = 0; i <= steps; i++) {
            double theta = (Math.PI * 2.0 * i) / steps;
            double r = radius * (0.91 + 0.09 * Math.cos(lobes * theta));
            float x = cx + (float) (r * Math.cos(theta));
            float y = cy + (float) (r * Math.sin(theta));
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        return path;
    }

    /**
     * 12-wave scalloped crest drawable with duotone vector glyph inside.
     */
    public static final class ScallopCrestDrawable extends Drawable {

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bgPath = new Path();
        private final Path glyphPath = new Path();
        private final RectF box = new RectF();
        private int glyph;
        private int intrinsicPx = AndroidUtilities.dp(20);

        public ScallopCrestDrawable(int bgColor, int fgColor, int glyph) {
            this.glyph = glyph;
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(bgColor);
            glyphPaint.setColor(fgColor);
            glyphPaint.setStyle(Paint.Style.FILL);
            strokePaint.setColor(fgColor);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        public void setSizePx(int px) {
            this.intrinsicPx = px;
        }

        public void setColors(int bgColor, int fgColor) {
            fillPaint.setColor(bgColor);
            glyphPaint.setColor(fgColor);
            strokePaint.setColor(fgColor);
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
            bgPath.set(buildScallopPath(cx, cy, rad, 12));
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            if (bgPath.isEmpty()) {
                onBoundsChange(b);
            }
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
                case GLYPH_KITTY: {
                    glyphPath.reset();
                    glyphPath.moveTo(cx - unit * 0.34f, cy + unit * 0.20f);
                    glyphPath.lineTo(cx - unit * 0.34f, cy - unit * 0.28f);
                    glyphPath.lineTo(cx - unit * 0.12f, cy - unit * 0.10f);
                    glyphPath.lineTo(cx + unit * 0.12f, cy - unit * 0.10f);
                    glyphPath.lineTo(cx + unit * 0.34f, cy - unit * 0.28f);
                    glyphPath.lineTo(cx + unit * 0.34f, cy + unit * 0.20f);
                    glyphPath.cubicTo(cx + unit * 0.24f, cy + unit * 0.36f, cx - unit * 0.24f, cy + unit * 0.36f, cx - unit * 0.34f, cy + unit * 0.20f);
                    glyphPath.close();
                    canvas.drawPath(glyphPath, glyphPaint);
                    break;
                }
                case GLYPH_STAR: {
                    glyphPath.reset();
                    for (int i = 0; i < 8; i++) {
                        double ang = i * Math.PI / 4.0 - Math.PI / 2.0;
                        float rad = (i % 2 == 0) ? unit * 0.42f : unit * 0.16f;
                        float px = cx + (float) (Math.cos(ang) * rad);
                        float py = cy + (float) (Math.sin(ang) * rad);
                        if (i == 0) glyphPath.moveTo(px, py);
                        else glyphPath.lineTo(px, py);
                    }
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

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            glyphPaint.setAlpha(alpha);
            strokePaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            glyphPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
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
            super(context);
            this.crest = new ScallopCrestDrawable(bgColor, fgColor, glyph);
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
