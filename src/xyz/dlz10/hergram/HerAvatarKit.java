/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Applies user-selected custom avatar silhouette clipping across 8 vector shapes:
 * Circle / Squircle / 12-Wave Scallop / Pill / Hex / Crystal / Heart / Star.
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
            case HerPrefs.SHAPE_HEX:
                tmpPath.set(HerDesign.buildRoundedPolygonPath(cx, cy, rad * 0.98f, 6, (float) (-Math.PI / 2.0)));
                break;
            case HerPrefs.SHAPE_CRYSTAL:
                tmpPath.set(HerDesign.buildRoundedPolygonPath(cx, cy, rad * 1.00f, 4, (float) (-Math.PI / 2.0)));
                break;
            case HerPrefs.SHAPE_HEART: {
                float s = rad * 1.05f;
                tmpPath.moveTo(cx, cy + s * 0.88f);
                tmpPath.cubicTo(cx - s * 1.15f, cy + s * 0.16f, cx - s * 1.08f, cy - s * 0.88f, cx, cy - s * 0.30f);
                tmpPath.cubicTo(cx + s * 1.08f, cy - s * 0.88f, cx + s * 1.15f, cy + s * 0.16f, cx, cy + s * 0.88f);
                tmpPath.close();
                break;
            }
            case HerPrefs.SHAPE_STAR: {
                int pts = 8;
                int total = pts * 2;
                float outerR = rad;
                float innerR = rad * 0.72f;
                for (int i = 0; i < total; i++) {
                    double ang = (Math.PI * 2.0 * i) / total - Math.PI / 2.0;
                    float r = (i % 2 == 0) ? outerR : innerR;
                    float px = cx + (float) (Math.cos(ang) * r);
                    float py = cy + (float) (Math.sin(ang) * r);
                    if (i == 0) tmpPath.moveTo(px, py);
                    else tmpPath.lineTo(px, py);
                }
                tmpPath.close();
                break;
            }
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
