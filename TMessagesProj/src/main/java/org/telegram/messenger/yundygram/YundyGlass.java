package org.telegram.messenger.yundygram;

import android.os.Build;

import org.telegram.messenger.LiteMode;
import org.telegram.messenger.SharedConfig;
import org.telegram.utils.glass.GlassEngine;

/**
 * Liquid Glass = Telegram's own glass engine (LiteMode.FLAG_LIQUID_GLASS) + chat blur.
 * YundyGram exposes it as one switch and a "reduce effects" master switch.
 */
public final class YundyGlass {

    private YundyGlass() {}

    public static boolean supported() {
        return Build.VERSION.SDK_INT >= 33 && SharedConfig.getDevicePerformanceClass() >= SharedConfig.PERFORMANCE_CLASS_AVERAGE;
    }

    public static boolean isEnabled() {
        return LiteMode.isEnabledSetting(LiteMode.FLAG_LIQUID_GLASS);
    }

    public static boolean isBlurEnabled() {
        return LiteMode.isEnabledSetting(LiteMode.FLAG_CHAT_BLUR);
    }

    public static void setEnabled(boolean on) {
        LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, on);
        if (on) {
            LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, true);
            YundyConfig.reduceEffects = false;
            YundyConfig.putBoolean("reduceEffects", false);
        }
        YundyConfig.liquidGlass = on;
        YundyConfig.putBoolean("liquidGlass", on);
        refresh();
    }

    /** Master switch: turns off glass, blur and heavy chat effects. */
    public static void setReduceEffects(boolean reduce) {
        YundyConfig.reduceEffects = reduce;
        YundyConfig.putBoolean("reduceEffects", reduce);
        if (reduce) {
            int v = LiteMode.getValue(true);
            v &= ~(LiteMode.FLAG_LIQUID_GLASS | LiteMode.FLAG_CHAT_BLUR | LiteMode.FLAG_CHAT_THANOS | LiteMode.FLAG_CHAT_SCALE);
            LiteMode.setAllFlags(v);
            YundyConfig.liquidGlass = false;
            YundyConfig.putBoolean("liquidGlass", false);
        }
        refresh();
    }

    private static void refresh() {
        try {
            GlassEngine.getCurrentGlassSettings();
        } catch (Throwable ignore) {
        }
    }
}
