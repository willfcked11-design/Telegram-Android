package org.telegram.messenger.yundygram.plugins;

import java.util.ArrayList;

/** Metadata of an installed plugin, read from the plugin file without executing it. */
public class PluginInfo {
    public String id;
    public String name;
    public String description;
    public String author;
    public String version;
    public int apiVersion;
    public String minVersion;
    public ArrayList<String> permissions = new ArrayList<>();
    public boolean enabled;
    public boolean loaded;
    public String error;
    public boolean exteraFormat; // uses the exteraGram-style shim (base_plugin)
}
