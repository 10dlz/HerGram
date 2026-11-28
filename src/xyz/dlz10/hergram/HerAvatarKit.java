/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Applies user-selected custom avatar silhouette clipping (Circle / Squircle / 12-Wave Scallop / Pill).
 */
public final class HerAvatarKit {

    private static final Path tmpPath = new Path();
    private static final RectF tmpRect = new RectF();

    private HerAvatarKit() {
    }

    public static boolean isCustomAvatarShape(float w, float h, float r) {
        return HerPrefs.avatarShape() != HerPrefs.SHAPE_CIRCLE
                && r > 0f && w > 0f
                && Math.abs(w - h) < 4f
                && r >= Math.min(w, h) * 0.40f;
    }

    public static boolean clipCanvasIfNeeded(Canvas canvas, float cx, float cy, float rx, float ry, boolean isAvatar) {
        if (!isAvatar || canvas == null) {
            return false;
        }
        int shape = HerPrefs.avatarShape();
        if (shape == HerPrefs.SHAPE_CIRCLE) {
            return false;
        }
        float rad = Math.min(rx, ry);
        tmpPath.reset();
        switch (shape) {
            case HerPrefs.SHAPE_SCALLOP:
                tmpPath.set(HerDesign.buildScallopPath(cx, cy, rad, 12));
                break;
            case HerPrefs.SHAPE_PILL:
                tmpRect.set(cx - rx, cy - ry, cx + rx, cy + ry);
                tmpPath.addRoundRect(tmpRect, rad * 0.46f, rad * 0.46f, Path.Direction.CW);
                break;
            case HerPrefs.SHAPE_SQUIRCLE:
            default:
                tmpRect.set(cx - rx, cy - ry, cx + rx, cy + ry);
                float r = rad * 0.34f;
                tmpPath.addRoundRect(tmpRect, r, r, Path.Direction.CW);
                break;
        }
        canvas.clipPath(tmpPath);
        return true;
    }
}
