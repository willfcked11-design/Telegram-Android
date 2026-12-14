package org.telegram.messenger.yundygram.plugins;

/** One row of a plugin's settings screen, rendered natively. */
public class PluginField {
    public static final int HEADER = 0;
    public static final int SWITCH = 1;
    public static final int TEXT = 2;
    public static final int INFO = 3;
    public static final int ACTION = 4;

    public int type;
    public String key;
    public String title;
    public String subtitle;
    public String value;      // current value as text ("true"/"false" for switches)
}
