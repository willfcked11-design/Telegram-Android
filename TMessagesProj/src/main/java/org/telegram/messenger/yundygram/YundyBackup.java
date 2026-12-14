package org.telegram.messenger.yundygram;

import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

/** Export/import of YundyGram settings (only the "yundygram" prefs: no accounts, keys or chats). */
public final class YundyBackup {

    private YundyBackup() {}

    private static final String FORMAT = "yundygram-settings";
    private static final int VERSION = 1;
    // machine-specific paths are not portable between devices
    private static final String[] SKIP = {"messageFontPath"};

    public static boolean export(Uri uri) {
        try {
            JSONObject root = new JSONObject();
            root.put("format", FORMAT);
            root.put("version", VERSION);
            JSONObject values = new JSONObject();
            for (Map.Entry<String, ?> e : YundyConfig.prefs().getAll().entrySet()) {
                if (skip(e.getKey())) continue;
                Object v = e.getValue();
                JSONObject item = new JSONObject();
                if (v instanceof Boolean) item.put("t", "b");
                else if (v instanceof Integer) item.put("t", "i");
                else if (v instanceof Float) item.put("t", "f");
                else if (v instanceof Long) item.put("t", "l");
                else if (v instanceof String) item.put("t", "s");
                else continue;
                item.put("v", v);
                values.put(e.getKey(), item);
            }
            root.put("values", values);
            try (OutputStream os = ApplicationLoader.applicationContext.getContentResolver().openOutputStream(uri, "wt")) {
                if (os == null) return false;
                os.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
            }
            return true;
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        }
    }

    public static boolean restore(Uri uri) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (InputStream is = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri)) {
                if (is == null) return false;
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) {
                    bos.write(buf, 0, n);
                    if (bos.size() > 1024 * 1024) return false;
                }
            }
            JSONObject root = new JSONObject(bos.toString("UTF-8"));
            if (!FORMAT.equals(root.optString("format"))) return false;
            JSONObject values = root.getJSONObject("values");
            SharedPreferences.Editor ed = YundyConfig.prefs().edit();
            Iterator<String> keys = values.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (skip(k)) continue;
                JSONObject item = values.getJSONObject(k);
                switch (item.optString("t")) {
                    case "b": ed.putBoolean(k, item.getBoolean("v")); break;
                    case "i": ed.putInt(k, item.getInt("v")); break;
                    case "f": ed.putFloat(k, (float) item.getDouble("v")); break;
                    case "l": ed.putLong(k, item.getLong("v")); break;
                    case "s": ed.putString(k, item.getString("v")); break;
                }
            }
            ed.commit();
            YundyConfig.reload();
            return true;
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        }
    }

    private static boolean skip(String key) {
        for (String s : SKIP) if (s.equals(key)) return true;
        return false;
    }
}
