package org.telegram.messenger.yundygram.plugins;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.SystemClock;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Entry point of the plugin system for the main code. The Python runtime lives in the app module
 * (Chaquopy) and registers itself as {@link #host}; builds without it simply have no plugins.
 */
public final class YundyPlugins {

    private YundyPlugins() {}

    public static final int API_VERSION = 1;

    /** Implemented by the app module (Chaquopy). */
    public interface Host {
        void start(List<String> enabledIds);
        List<PluginInfo> list();
        String install(Uri uri);              // null = ok, otherwise error text
        void setEnabled(String id, boolean enabled);
        void delete(String id);
        List<PluginField> fields(String id);
        void onField(String id, String key, String value); // switch/text change or action click
        String onOutgoingText(int account, long dialogId, String text); // null = cancel sending
    }

    public static volatile Host host;

    private static final String PREFS = "yundygram_plugins";
    private static volatile boolean started;

    public static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isSupported() {
        return host != null;
    }

    public static boolean isSafeMode() {
        return prefs().getBoolean("safeMode", false);
    }

    public static void setSafeMode(boolean on) {
        prefs().edit().putBoolean("safeMode", on).putInt("crashes", 0).apply();
    }

    public static boolean isEnabled(String id) {
        return prefs().getBoolean("enabled_" + id, false);
    }

    public static void storeEnabled(String id, boolean on) {
        prefs().edit().putBoolean("enabled_" + id, on).apply();
    }

    public static boolean isActive() {
        return started && host != null && !isSafeMode();
    }

    /**
     * Called once after app start. Crash-loop guard: if the previous start died while loading plugins
     * twice in a row, safe mode is switched on automatically.
     */
    public static void onAppStart() {
        final Host h = host;
        if (h == null || started) return;
        SharedPreferences p = prefs();
        if (p.getBoolean("loading", false)) {
            int crashes = p.getInt("crashes", 0) + 1;
            p.edit().putInt("crashes", crashes).putBoolean("loading", false).commit();
            log("previous start crashed while loading plugins (" + crashes + ")");
            if (crashes >= 2) {
                p.edit().putBoolean("safeMode", true).putInt("crashes", 0).commit();
                log("safe mode turned on automatically");
            }
        }
        if (isSafeMode()) {
            log("safe mode: plugins are not loaded");
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            ArrayList<String> ids = new ArrayList<>();
            for (String key : prefs().getAll().keySet()) {
                if (key.startsWith("enabled_") && prefs().getBoolean(key, false)) ids.add(key.substring(8));
            }
            if (ids.isEmpty()) {
                started = true;
                return;
            }
            prefs().edit().putBoolean("loading", true).commit();
            long t = SystemClock.elapsedRealtime();
            try {
                h.start(ids);
            } catch (Throwable e) {
                log("runtime start failed: " + e);
            }
            prefs().edit().putBoolean("loading", false).putInt("crashes", 0).commit();
            started = true;
            log("plugins started in " + (SystemClock.elapsedRealtime() - t) + " ms");
        });
    }

    /** Hook from SendMessagesHelper: returns the text to send, or null to cancel. */
    public static String onOutgoingText(int account, long dialogId, String text) {
        if (!isActive() || text == null) return text;
        try {
            long t = SystemClock.elapsedRealtime();
            String r = host.onOutgoingText(account, dialogId, text);
            long d = SystemClock.elapsedRealtime() - t;
            if (d > 300) log("on_send_message took " + d + " ms");
            return r;
        } catch (Throwable e) {
            log("on_send_message failed: " + e);
            return text;
        }
    }

    // --- execution log ---

    private static final ArrayList<String> logLines = new ArrayList<>();
    private static final int MAX_LOG = 400;

    public static void log(String line) {
        String s = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + "  " + line;
        synchronized (logLines) {
            logLines.add(s);
            while (logLines.size() > MAX_LOG) logLines.remove(0);
        }
        FileLog.d("[plugins] " + line);
        Utilities.globalQueue.postRunnable(() -> appendLogFile(s));
    }

    private static void appendLogFile(String s) {
        try {
            File dir = new File(ApplicationLoader.applicationContext.getFilesDir(), "yundygram/plugins");
            dir.mkdirs();
            File f = new File(dir, "log.txt");
            if (f.length() > 256 * 1024) f.delete();
            try (FileWriter w = new FileWriter(f, true)) {
                w.write(s);
                w.write('\n');
            }
        } catch (Exception ignore) {
        }
    }

    public static List<String> getLog() {
        synchronized (logLines) {
            ArrayList<String> copy = new ArrayList<>(logLines);
            Collections.reverse(copy);
            return copy;
        }
    }

    public static void clearLog() {
        synchronized (logLines) {
            logLines.clear();
        }
        new File(ApplicationLoader.applicationContext.getFilesDir(), "yundygram/plugins/log.txt").delete();
    }
}
