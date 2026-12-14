package org.telegram.messenger.yundygram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/**
 * All YundyGram settings. Stored in SharedPreferences "yundygram"; survive restarts and app updates.
 * Every feature has its own flag. Experimental features default to off.
 */
public final class YundyConfig {

    private YundyConfig() {}

    private static final String PREFS = "yundygram";
    private static volatile boolean loaded;

    // --- Message outline (Black Outline) ---
    public static boolean outlineEnabled;
    public static boolean outlineSeparate;      // separate colors for incoming/outgoing
    public static int outlineColorIn;
    public static int outlineColorOut;
    public static float outlineWidthDp;         // 0.5 .. 4
    public static int outlineAlpha;             // 0..255
    public static int fillAlpha;                // 0..255, bubble fill transparency
    public static boolean bubbleTails;

    // --- Appearance / performance ---
    public static boolean liquidGlass;          // blurred translucent bars (Android 12+)
    public static boolean reduceEffects;        // master switch: disables blur and heavy effects
    public static String messageFontPath;       // null = system font

    // --- Privacy ---
    public static boolean ghostMode;
    public static boolean hideTyping;
    public static boolean hideRecording;
    public static boolean noReadReceipts;
    public static boolean noStoryViews;
    public static boolean hideOnline;
    public static boolean ghostQuickToggle;

    // --- Media / interface ---
    public static int photoQuality;             // JPEG quality for standard photos (upstream 80)
    public static boolean videoMax;             // preselect the best video quality
    public static boolean hidePromo;            // hide Premium/Stars/Business/Gift entries in Settings

    public static int photoJpegQuality() {
        load();
        return photoQuality;
    }

    public static boolean videoMaxQuality() {
        load();
        return videoMax;
    }

    public static boolean hidePromoItems() {
        load();
        return hidePromo;
    }

    // --- Updates ---
    public static boolean autoUpdates;

    public static boolean autoUpdateCheck() {
        load();
        return autoUpdates;
    }

    // --- Experimental ---
    public static boolean experimentalEnabled;

    public static void load() {
        if (loaded) return; // hot path: called while drawing bubbles
        loadSync();
    }

    private static synchronized void loadSync() {
        if (loaded) return;
        SharedPreferences p = prefs();
        outlineEnabled = p.getBoolean("outlineEnabled", false);
        outlineSeparate = p.getBoolean("outlineSeparate", false);
        outlineColorIn = p.getInt("outlineColorIn", 0xFFFFFFFF);
        outlineColorOut = p.getInt("outlineColorOut", 0xFFFFFFFF);
        outlineWidthDp = p.getFloat("outlineWidthDp", 1.5f);
        outlineAlpha = p.getInt("outlineAlpha", 255);
        fillAlpha = p.getInt("fillAlpha", 255);
        bubbleTails = p.getBoolean("bubbleTails", true);

        liquidGlass = p.getBoolean("liquidGlass", false);
        reduceEffects = p.getBoolean("reduceEffects", false);
        messageFontPath = p.getString("messageFontPath", null);

        ghostMode = p.getBoolean("ghostMode", false);
        hideTyping = p.getBoolean("hideTyping", false);
        hideRecording = p.getBoolean("hideRecording", false);
        noReadReceipts = p.getBoolean("noReadReceipts", false);
        noStoryViews = p.getBoolean("noStoryViews", false);
        hideOnline = p.getBoolean("hideOnline", false);
        ghostQuickToggle = p.getBoolean("ghostQuickToggle", true);

        experimentalEnabled = p.getBoolean("experimentalEnabled", false);
        autoUpdates = p.getBoolean("autoUpdates", true);
        photoQuality = p.getInt("photoQuality", 80);
        videoMax = p.getBoolean("videoMax", false);
        hidePromo = p.getBoolean("hidePromo", false);
        loaded = true;
    }

    public static synchronized void reload() {
        loaded = false;
        loadSync();
    }

    public static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void putBoolean(String key, boolean value) {
        prefs().edit().putBoolean(key, value).apply();
    }

    public static void putInt(String key, int value) {
        prefs().edit().putInt(key, value).apply();
    }

    public static void putFloat(String key, float value) {
        prefs().edit().putFloat(key, value).apply();
    }

    public static void putString(String key, String value) {
        if (value == null) {
            prefs().edit().remove(key).apply();
        } else {
            prefs().edit().putString(key, value).apply();
        }
    }

    // --- effective privacy switches (ghost mode turns on the whole set) ---

    public static boolean shouldHideTyping() {
        load();
        return ghostMode || hideTyping;
    }

    public static boolean shouldHideRecording() {
        load();
        return ghostMode || hideRecording;
    }

    public static boolean shouldSkipReadReceipts() {
        load();
        return ghostMode || noReadReceipts;
    }

    public static boolean shouldSkipStoryViews() {
        load();
        return ghostMode || noStoryViews;
    }

    public static boolean shouldHideOnline() {
        load();
        return ghostMode || hideOnline;
    }

    public static boolean blurAllowed() {
        load();
        return liquidGlass && !reduceEffects && android.os.Build.VERSION.SDK_INT >= 31;
    }
}
