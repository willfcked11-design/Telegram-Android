package org.telegram.messenger.yundygram;

import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.Theme;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Built-in "Black Outline AMOLED" theme. Generated from the bundled Night theme with pure-black
 * surfaces and white/grey text, installed as a regular Telegram theme (shows up in the theme list).
 */
public final class YundyTheme {

    private YundyTheme() {}

    public static final String THEME_NAME = "YundyGram Black Outline";

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREY = 0xFFAAAAAA;

    private static Map<String, Integer> overrides() {
        Map<String, Integer> m = new LinkedHashMap<>();
        String[] black = {
                "windowBackgroundWhite", "windowBackgroundGray", "actionBarDefault", "actionBarDefaultArchived",
                "actionBarActionModeDefault", "actionBarDefaultSubmenuBackground", "actionBarDefaultSearchPlaceholder",
                "chat_wallpaper", "chat_inBubble", "chat_outBubble", "chat_messagePanelBackground",
                "chat_emojiPanelBackground", "chat_topPanelBackground", "chat_searchPanelBackground",
                "chats_menuBackground", "dialogBackground", "dialogBackgroundGray", "windowBackgroundGrayShadow",
                "chat_inMediaBackground", "chat_outMediaBackground", "chat_goDownButton", "chat_unreadMessagesStartBackground",
                "chat_inBubbleSelected", "chat_outBubbleSelected", "graySection", "featuredStickers_addedIcon_background",
                "chats_pinnedOverlay", "chats_tabletSelectedOverlay", "player_background", "inappPlayerBackground",
                "returnToCallBackground", "location_actionBackground", "chat_attachContainer"
        };
        for (String k : black) m.put(k, BLACK);
        // selection feedback must stay visible on black
        m.put("chat_inBubbleSelected", 0xFF1C1C1E);
        m.put("chat_outBubbleSelected", 0xFF1C1C1E);
        m.put("chat_selectedBackground", 0x33FFFFFF);
        m.put("actionBarDefaultSubmenuBackground", 0xFF121212);
        m.put("dialogBackground", 0xFF0E0E0E);
        m.put("divider", 0xFF262626);
        m.put("chat_inBubbleShadow", 0x00000000);
        m.put("chat_outBubbleShadow", 0x00000000);
        String[] white = {
                "chat_messageTextIn", "chat_messageTextOut", "windowBackgroundWhiteBlackText", "actionBarDefaultTitle",
                "chats_name", "chats_nameMessage", "chat_inReplyMessageText", "chat_outReplyMessageText", "dialogTextBlack",
                "actionBarDefaultIcon", "chat_messagePanelText", "chats_menuItemText"
        };
        for (String k : white) m.put(k, WHITE);
        String[] grey = {
                "chat_inTimeText", "chat_outTimeText", "windowBackgroundWhiteGrayText", "windowBackgroundWhiteGrayText2",
                "windowBackgroundWhiteGrayText3", "windowBackgroundWhiteGrayText4", "windowBackgroundWhiteGrayText5",
                "windowBackgroundWhiteGrayText6", "windowBackgroundWhiteGrayText8", "chats_message", "chats_date",
                "chat_inViews", "chat_outViews", "chat_messagePanelHint", "actionBarDefaultSubtitle", "dialogTextGray",
                "chats_message_threeLines", "chat_inReplyMediaMessageText", "chat_outReplyMediaMessageText",
                "chat_inFileInfoText", "chat_outFileInfoText", "chat_inAudioDurationText", "chat_outAudioDurationText"
        };
        for (String k : grey) m.put(k, GREY);
        return m;
    }

    private static boolean isSurfaceKey(String key) {
        String k = key.toLowerCase();
        if (!(k.contains("background") || k.contains("bubble") || k.contains("wallpaper"))) return false;
        String[] skip = {"text", "icon", "line", "name", "check", "unread", "badge", "counter", "button", "progress",
                "radio", "switch", "selected", "shadow", "link", "gradient", "overlay", "action", "avatar", "toast"};
        for (String s : skip) if (k.contains(s)) return false;
        return true;
    }

    private static boolean isDark(int c) {
        int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF, a = (c >>> 24);
        return a >= 0xC0 && Math.max(r, Math.max(g, b)) < 0x40;
    }

    /** Builds the .attheme file from assets/night.attheme. */
    public static File generate() throws Exception {
        Map<String, Integer> over = overrides();
        StringBuilder out = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(ApplicationLoader.applicationContext.getAssets().open("night.attheme"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("WPS")) break; // no embedded wallpaper
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                if (key.startsWith("chat_outBubbleGradient") && !key.equals("chat_outBubbleGradientSelectedOverlay")) continue;
                if (key.equals("wallpaperFileOffset")) continue;
                if (over.containsKey(key)) continue;
                int value;
                try {
                    String v = line.substring(eq + 1).trim();
                    value = v.startsWith("#") ? (int) Long.parseLong(v.substring(1), 16) : Integer.parseInt(v);
                } catch (Exception e) {
                    continue;
                }
                if (isSurfaceKey(key) && isDark(value)) value = BLACK;
                out.append(key).append('=').append(value).append('\n');
            }
        }
        for (Map.Entry<String, Integer> e : over.entrySet()) {
            out.append(e.getKey()).append('=').append(e.getValue()).append('\n');
        }
        File file = new File(ApplicationLoader.applicationContext.getCacheDir(), THEME_NAME + ".attheme");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(out.toString().getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    public static boolean isApplied() {
        Theme.ThemeInfo t = Theme.getActiveTheme();
        return t != null && t.name != null && t.name.startsWith(THEME_NAME);
    }

    /** Installs + applies the theme and turns on the default outline (1.5dp white, 17dp corners). */
    public static boolean apply(boolean resetOutlineDefaults) {
        try {
            File f = generate();
            Theme.ThemeInfo info = Theme.applyThemeFile(f, THEME_NAME, null, false);
            if (info == null) return false;
            YundyConfig.load();
            YundyConfig.outlineEnabled = true;
            YundyConfig.putBoolean("outlineEnabled", true);
            if (resetOutlineDefaults) {
                resetOutline();
            }
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needSetDayNightTheme, info, false, null, -1);
            return true;
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        }
    }

    public static void resetOutline() {
        YundyConfig.outlineSeparate = false;
        YundyConfig.outlineColorIn = WHITE;
        YundyConfig.outlineColorOut = WHITE;
        YundyConfig.outlineWidthDp = 1.5f;
        YundyConfig.outlineAlpha = 255;
        YundyConfig.fillAlpha = 255;
        YundyConfig.bubbleTails = true;
        SharedPreferences.Editor e = YundyConfig.prefs().edit();
        e.putBoolean("outlineSeparate", false).putInt("outlineColorIn", WHITE).putInt("outlineColorOut", WHITE)
                .putFloat("outlineWidthDp", 1.5f).putInt("outlineAlpha", 255).putInt("fillAlpha", 255)
                .putBoolean("bubbleTails", true).apply();
        setBubbleRadius(17);
    }

    public static void setBubbleRadius(int r) {
        SharedConfig.bubbleRadius = r;
        MessagesController.getGlobalMainSettings().edit().putInt("bubbleRadius", r).apply();
    }
}
