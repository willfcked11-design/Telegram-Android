package org.telegram.messenger.yundygram;

import android.graphics.Typeface;
import android.net.Uri;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Custom font for message text. The file is copied into app-private storage. */
public final class YundyFonts {

    private YundyFonts() {}

    private static Typeface cached;
    private static String cachedPath;

    public static Typeface messageTypeface() {
        YundyConfig.load();
        String path = YundyConfig.messageFontPath;
        if (path == null) {
            return null;
        }
        if (cached != null && path.equals(cachedPath)) {
            return cached;
        }
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            cached = Typeface.createFromFile(f);
            cachedPath = path;
            return cached;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /** Called from Theme.createCommonMessageResources(). */
    public static void applyToMessagePaints() {
        Typeface tf = messageTypeface();
        if (Theme.chat_msgTextPaint != null) Theme.chat_msgTextPaint.setTypeface(tf);
        if (Theme.chat_msgGameTextPaint != null) Theme.chat_msgGameTextPaint.setTypeface(tf);
        if (Theme.chat_replyTextPaint != null) Theme.chat_replyTextPaint.setTypeface(tf);
        if (Theme.chat_quoteTextPaint != null) Theme.chat_quoteTextPaint.setTypeface(tf);
    }

    /** Imports a font from a content Uri. Returns true if the font loads. */
    public static boolean importFont(Uri uri) {
        File dir = new File(ApplicationLoader.applicationContext.getFilesDir(), "yundygram/fonts");
        dir.mkdirs();
        File tmp = new File(dir, "import.tmp");
        try (InputStream in = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(tmp)) {
            if (in == null) return false;
            byte[] buf = new byte[16384];
            int n;
            long total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 30L * 1024 * 1024) return false; // sanity limit
                out.write(buf, 0, n);
            }
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        }
        try {
            Typeface tf = Typeface.createFromFile(tmp);
            if (tf == null) return false;
        } catch (Throwable e) {
            tmp.delete();
            return false;
        }
        File target = new File(dir, "message_" + System.currentTimeMillis() + ".font");
        if (!tmp.renameTo(target)) return false;
        File[] old = dir.listFiles();
        if (old != null) for (File f : old) if (!f.equals(target) && f.getName().startsWith("message_")) f.delete();
        YundyConfig.messageFontPath = target.getAbsolutePath();
        YundyConfig.putString("messageFontPath", YundyConfig.messageFontPath);
        cached = null;
        return true;
    }

    public static void resetFont() {
        YundyConfig.messageFontPath = null;
        YundyConfig.putString("messageFontPath", null);
        cached = null;
        cachedPath = null;
    }
}
