/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Applies user-selected Material You 3 Expressive avatar silhouette clipping across 12 vector shapes:
 * Circle / Squircle / Wave 12 / Card / Hex / Crystal / Heart / Soft Burst / Clover 4 / Cookie 7 / Flower 9 / Arch.
 */
public final class HerAvatarKit {

    public static final String[] SHAPE_NAMES = {
            "Круг",
            "Сквиркл",
            "Волна 12",
            "Карточка",
            "Гексагон",
            "Кристалл",
            "Сердце",
            "Всплеск",
            "Клевер 4",
            "Печенье 7",
            "Цветок 9",
            "Арка M3"
    };

    private static final Path tmpPath = new Path();
    private static final RectF tmpRect = new RectF();

    private HerAvatarKit() {
    }

    public static boolean isCustomAvatarShape(float w, float h, float r) {
        if (HerPrefs.avatarShape() == HerPrefs.SHAPE_CIRCLE || r <= 0f || w <= 0f || h <= 0f) {
            return false;
        }
        float minSide = Math.min(w, h);
        float maxDiff = Math.max(6f, minSide * 0.09f);
        return Math.abs(w - h) <= maxDiff && r >= minSide * 0.34f;
    }

    public static boolean isUniformCircleRadii(int[] radii, float w, float h) {
        if (radii == null || radii.length < 4 || HerPrefs.avatarShape() == HerPrefs.SHAPE_CIRCLE) {
            return false;
        }
        int r0 = radii[0];
        if (r0 <= 0) return false;
        for (int i = 1; i < 4; i++) {
            if (Math.abs(radii[i] - r0) > 2) return false;
        }
        return isCustomAvatarShape(w, h, r0);
    }

    public static void buildShapePath(Path out, int shape, float cx, float cy, float rx, float ry) {
        out.reset();
        float rad = Math.min(rx, ry);
        switch (shape) {
            case HerPrefs.SHAPE_CIRCLE:
                out.addCircle(cx, cy, rad, Path.Direction.CW);
                break;
            case HerPrefs.SHAPE_SCALLOP:
                out.set(HerDesign.buildScallopPath(cx, cy, rad, 12));
                break;
            case HerPrefs.SHAPE_CLOVER4:
                out.set(HerDesign.buildWavePath(cx, cy, rad, 4, 0.19f));
                break;
            case HerPrefs.SHAPE_COOKIE7:
                out.set(HerDesign.buildWavePath(cx, cy, rad, 7, 0.145f));
                break;
            case HerPrefs.SHAPE_FLOWER9:
                out.set(HerDesign.buildWavePath(cx, cy, rad, 9, 0.135f));
                break;
            case HerPrefs.SHAPE_ARCH:
                out.set(HerDesign.buildArchPath(cx, cy, rx, ry));
                break;
            case HerPrefs.SHAPE_PILL:
                tmpRect.set(cx - rx, cy - ry, cx + rx, cy + ry);
                out.addRoundRect(tmpRect, rad * 0.38f, rad * 0.38f, Path.Direction.CW);
                break;
            case HerPrefs.SHAPE_HEX:
                out.set(HerDesign.buildRoundedPolygonPath(cx, cy, rad * 0.98f, 6, (float) (-Math.PI / 2.0)));
                break;
            case HerPrefs.SHAPE_CRYSTAL:
                out.set(HerDesign.buildRoundedPolygonPath(cx, cy, rad * 1.00f, 4, (float) (-Math.PI / 2.0)));
                break;
            case HerPrefs.SHAPE_HEART: {
                float s = rad * 1.04f;
                out.moveTo(cx, cy + s * 0.88f);
                out.cubicTo(cx - s * 1.15f, cy + s * 0.16f, cx - s * 1.08f, cy - s * 0.88f, cx, cy - s * 0.28f);
                out.cubicTo(cx + s * 1.08f, cy - s * 0.88f, cx + s * 1.15f, cy + s * 0.16f, cx, cy + s * 0.88f);
                out.close();
                break;
            }
            case HerPrefs.SHAPE_STAR:
                out.set(HerDesign.buildSoftBurstPath(cx, cy, rad));
                break;
            case HerPrefs.SHAPE_SQUIRCLE:
            default:
                tmpRect.set(cx - rx, cy - ry, cx + rx, cy + ry);
                float r = rad * 0.52f;
                out.addRoundRect(tmpRect, r, r, Path.Direction.CW);
                break;
        }
    }

    public static boolean clipCanvasIfNeeded(Canvas canvas, float cx, float cy, float rx, float ry, boolean isAvatar) {
        if (!isAvatar || canvas == null) {
            return false;
        }
        int shape = HerPrefs.avatarShape();
        if (shape == HerPrefs.SHAPE_CIRCLE) {
            return false;
        }
        buildShapePath(tmpPath, shape, cx, cy, rx, ry);
        canvas.clipPath(tmpPath);
        return true;
    }
}
