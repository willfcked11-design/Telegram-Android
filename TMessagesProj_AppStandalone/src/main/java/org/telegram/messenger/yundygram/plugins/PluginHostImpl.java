package org.telegram.messenger.yundygram.plugins;

import android.net.Uri;
import android.widget.Toast;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Chaquopy-backed plugin host (app module). All Python calls go through yundygram_host.py. */
public class PluginHostImpl implements YundyPlugins.Host {

    private static final Pattern ID_RE = Pattern.compile("^[A-Za-z][A-Za-z0-9_\\-]{1,63}$");
    private static final int MAX_SIZE = 2 * 1024 * 1024;

    private PyObject hostModule;
    private final Object lock = new Object();

    /** Methods callable from Python. */
    public static class Bridge {
        public String getSetting(String id, String key) {
            return YundyPlugins.prefs().getString("s_" + id + "_" + key, null);
        }

        public void setSetting(String id, String key, String value) {
            YundyPlugins.prefs().edit().putString("s_" + id + "_" + key, value).apply();
        }

        public void log(String id, String msg) {
            YundyPlugins.log("[" + id + "] " + msg);
        }

        public void toast(String text) {
            AndroidUtilities.runOnUIThread(() -> Toast.makeText(ApplicationLoader.applicationContext, text, Toast.LENGTH_SHORT).show());
        }
    }

    private static File pluginsDir() {
        File d = new File(ApplicationLoader.applicationContext.getFilesDir(), "yundygram/plugins");
        d.mkdirs();
        return d;
    }

    private static File pluginFile(String id) {
        return new File(new File(pluginsDir(), id), "plugin.py");
    }

    private PyObject host() {
        synchronized (lock) {
            if (hostModule == null) {
                if (!Python.isStarted()) {
                    Python.start(new AndroidPlatform(ApplicationLoader.applicationContext));
                }
                hostModule = Python.getInstance().getModule("yundygram_host");
                hostModule.callAttr("init", new Bridge());
            }
            return hostModule;
        }
    }

    private boolean runtimeStarted() {
        synchronized (lock) {
            return hostModule != null;
        }
    }

    // --- metadata (read without executing the plugin) ---

    private static String meta(String src, String name) {
        Matcher m = Pattern.compile("(?m)^" + Pattern.quote(name) + "\\s*=\\s*(?:\"\"\"([\\s\\S]*?)\"\"\"|\"([^\"\\n]*)\"|'([^'\\n]*)'|(\\d+))").matcher(src);
        if (!m.find()) return null;
        for (int i = 1; i <= 4; i++) if (m.group(i) != null) return m.group(i).trim();
        return null;
    }

    private static ArrayList<String> metaList(String src, String name) {
        ArrayList<String> out = new ArrayList<>();
        Matcher m = Pattern.compile("(?m)^" + Pattern.quote(name) + "\\s*=\\s*\\[([^\\]]*)\\]").matcher(src);
        if (m.find()) {
            Matcher item = Pattern.compile("[\"']([a-z_.]+)[\"']").matcher(m.group(1));
            while (item.find()) out.add(item.group(1));
        }
        return out;
    }

    static PluginInfo parse(String src) {
        PluginInfo info = new PluginInfo();
        info.id = meta(src, "__id__");
        info.name = meta(src, "__name__");
        info.description = meta(src, "__description__");
        info.author = meta(src, "__author__");
        info.version = meta(src, "__version__");
        info.minVersion = meta(src, "__min_version__");
        String api = meta(src, "__api_version__");
        try {
            info.apiVersion = api == null ? YundyPlugins.API_VERSION : Integer.parseInt(api);
        } catch (NumberFormatException e) {
            info.apiVersion = -1;
        }
        info.permissions = metaList(src, "__permissions__");
        info.exteraFormat = src.contains("from base_plugin import") || src.contains("import base_plugin");
        if (info.exteraFormat && !info.permissions.contains("messages.outgoing") && src.contains("add_on_send_message_hook")) {
            info.permissions.add("messages.outgoing");
        }
        if (info.name == null) info.name = info.id;
        return info;
    }

    private static String read(File f) throws Exception {
        try (InputStream in = new java.io.FileInputStream(f)) {
            return readAll(in);
        }
    }

    private static String readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
            if (bos.size() > MAX_SIZE) throw new IllegalStateException("file is too big");
        }
        return bos.toString("UTF-8");
    }

    // --- Host ---

    @Override
    public void start(List<String> enabledIds) {
        for (String id : enabledIds) {
            load(id);
        }
    }

    private String load(String id) {
        File f = pluginFile(id);
        if (!f.exists()) return "not installed";
        try {
            PluginInfo info = parse(read(f));
            if (info.apiVersion != YundyPlugins.API_VERSION) {
                String err = "unsupported __api_version__ " + info.apiVersion + " (supported: " + YundyPlugins.API_VERSION + ")";
                YundyPlugins.log("[" + id + "] " + err);
                return err;
            }
            PyObject r = host().callAttr("load", id, f.getAbsolutePath(), new JSONArray(info.permissions).toString());
            return r == null ? null : r.toString();
        } catch (Throwable e) {
            YundyPlugins.log("[" + id + "] load failed: " + e);
            return e.toString();
        }
    }

    @Override
    public List<PluginInfo> list() {
        ArrayList<PluginInfo> out = new ArrayList<>();
        File[] dirs = pluginsDir().listFiles();
        if (dirs == null) return out;
        for (File d : dirs) {
            File f = new File(d, "plugin.py");
            if (!d.isDirectory() || !f.exists()) continue;
            try {
                PluginInfo info = parse(read(f));
                info.id = d.getName();
                info.enabled = YundyPlugins.isEnabled(info.id);
                if (runtimeStarted()) {
                    info.loaded = host().callAttr("is_loaded", info.id).toBoolean();
                    PyObject err = host().callAttr("error", info.id);
                    info.error = err == null ? null : err.toString();
                }
                if (info.apiVersion != YundyPlugins.API_VERSION) {
                    info.error = "API " + info.apiVersion + " is not supported";
                }
                out.add(info);
            } catch (Throwable e) {
                YundyPlugins.log("list: " + d.getName() + ": " + e);
            }
        }
        return out;
    }

    @Override
    public String install(Uri uri) {
        try {
            String src;
            try (InputStream in = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri)) {
                if (in == null) return "cannot open file";
                src = readAll(in);
            }
            PluginInfo info = parse(src);
            if (info.id == null || !ID_RE.matcher(info.id).matches()) {
                return "__id__ is missing or invalid";
            }
            if (info.apiVersion != YundyPlugins.API_VERSION) {
                return "__api_version__ " + info.apiVersion + " is not supported";
            }
            File dir = new File(pluginsDir(), info.id);
            dir.mkdirs();
            boolean wasEnabled = YundyPlugins.isEnabled(info.id);
            if (runtimeStarted()) host().callAttr("unload", info.id);
            try (FileOutputStream out = new FileOutputStream(new File(dir, "plugin.py"))) {
                out.write(src.getBytes(StandardCharsets.UTF_8));
            }
            YundyPlugins.log("[" + info.id + "] installed " + (info.version == null ? "" : info.version));
            if (wasEnabled && YundyPlugins.isActive()) {
                load(info.id);
            }
            return null;
        } catch (Throwable e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }

    @Override
    public void setEnabled(String id, boolean enabled) {
        YundyPlugins.storeEnabled(id, enabled);
        if (YundyPlugins.isSafeMode()) return;
        if (enabled) {
            load(id);
        } else if (runtimeStarted()) {
            host().callAttr("unload", id);
            YundyPlugins.log("[" + id + "] disabled");
        }
    }

    @Override
    public void delete(String id) {
        setEnabled(id, false);
        File dir = new File(pluginsDir(), id);
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) f.delete();
        dir.delete();
        android.content.SharedPreferences.Editor e = YundyPlugins.prefs().edit();
        for (String k : YundyPlugins.prefs().getAll().keySet()) {
            if (k.startsWith("s_" + id + "_") || k.equals("enabled_" + id)) e.remove(k);
        }
        e.apply();
        YundyPlugins.log("[" + id + "] deleted");
    }

    @Override
    public List<PluginField> fields(String id) {
        ArrayList<PluginField> out = new ArrayList<>();
        if (!runtimeStarted()) return out;
        try {
            JSONArray arr = new JSONArray(host().callAttr("fields", id).toString());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                PluginField f = new PluginField();
                switch (o.optString("type")) {
                    case "header": f.type = PluginField.HEADER; break;
                    case "switch": f.type = PluginField.SWITCH; break;
                    case "text": f.type = PluginField.TEXT; break;
                    case "action": f.type = PluginField.ACTION; break;
                    default: f.type = PluginField.INFO; break;
                }
                f.key = o.optString("key", null);
                f.title = o.optString("title", "");
                f.subtitle = o.isNull("subtitle") ? null : o.optString("subtitle", null);
                f.value = o.optString("value", null);
                out.add(f);
            }
        } catch (Throwable e) {
            YundyPlugins.log("[" + id + "] fields: " + e);
        }
        return out;
    }

    @Override
    public void onField(String id, String key, String value) {
        if (!runtimeStarted()) return;
        try {
            host().callAttr("on_field", id, key, value);
        } catch (Throwable e) {
            YundyPlugins.log("[" + id + "] " + key + ": " + e);
        }
    }

    @Override
    public String onOutgoingText(int account, long dialogId, String text) {
        if (!runtimeStarted()) return text;
        PyObject r = host().callAttr("on_send", account, dialogId, text);
        return r == null ? null : r.toString();
    }
}
