package org.telegram.messenger.yundygram;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

import org.telegram.messenger.AndroidUtilities;

/**
 * Black Outline: draws a stroke that follows the exact bubble path (tail included),
 * and builds a tail-less rounded path when tails are disabled. Called from MessageDrawable.
 */
public final class YundyOutline {

    private YundyOutline() {}

    private static final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF tmpRect = new RectF();
    private static final float[] radii = new float[8];

    static {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public static boolean active() {
        YundyConfig.load();
        return YundyConfig.outlineEnabled;
    }

    public static boolean noTails() {
        YundyConfig.load();
        return YundyConfig.outlineEnabled && !YundyConfig.bubbleTails;
    }

    /** Multiplier applied to the bubble fill alpha (0..1). */
    public static float fillAlphaFactor() {
        YundyConfig.load();
        return YundyConfig.outlineEnabled ? YundyConfig.fillAlpha / 255f : 1f;
    }

    public static void drawStroke(Canvas canvas, Path path, boolean out, int drawableAlpha) {
        YundyConfig.load();
        int color = (YundyConfig.outlineSeparate && !out) ? YundyConfig.outlineColorIn : YundyConfig.outlineColorOut;
        int a = (int) ((color >>> 24) * (YundyConfig.outlineAlpha / 255f) * (drawableAlpha / 255f));
        if (a <= 0) {
            return;
        }
        strokePaint.setColor((color & 0x00FFFFFF) | (a << 24));
        strokePaint.setStrokeWidth(Math.max(1f, AndroidUtilities.dpf2(YundyConfig.outlineWidthDp)));
        canvas.drawPath(path, strokePaint);
    }

    /** Rounded bubble without the tail, occupying the same area as the tailed text bubble. */
    public static void buildNoTailPath(Path path, Rect bounds, int padding, int rad, int nearRad, boolean out, boolean topNear, boolean bottomNear) {
        path.rewind();
        float left = out ? bounds.left + padding : bounds.left + dp(8);
        float right = out ? bounds.right - dp(8) : bounds.right - padding;
        tmpRect.set(left, bounds.top + padding, right, bounds.bottom - padding);
        float half = tmpRect.height() / 2f;
        float r = Math.min(rad, half);
        float n = Math.min(nearRad, half);
        // corners: TL, TR, BR, BL; the side facing the tail uses the "near" radius when grouped
        float tl = out ? r : (topNear ? n : r);
        float tr = out ? (topNear ? n : r) : r;
        float br = out ? (bottomNear ? n : r) : r;
        float bl = out ? r : (bottomNear ? n : r);
        radii[0] = radii[1] = tl;
        radii[2] = radii[3] = tr;
        radii[4] = radii[5] = br;
        radii[6] = radii[7] = bl;
        path.addRoundRect(tmpRect, radii, Path.Direction.CW);
    }
}
