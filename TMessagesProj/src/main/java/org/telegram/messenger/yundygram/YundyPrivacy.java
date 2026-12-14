package org.telegram.messenger.yundygram;

/**
 * Client-side privacy gates. They only stop THIS client from sending a request; nothing on the
 * server is changed or bypassed. Limitations are listed in the privacy screen and KNOWN_ISSUES.md.
 */
public final class YundyPrivacy {

    private YundyPrivacy() {}

    // explicit user actions ("Mark as read") pass through the gates
    private static int forceDepth;

    public static void forced(Runnable r) {
        forceDepth++;
        try {
            r.run();
        } finally {
            forceDepth--;
        }
    }

    public static boolean isForced() {
        return forceDepth > 0;
    }

    /**
     * sendTyping action ids (MessagesController): 0 typing, 1 rec audio, 2 cancel, 3 upload doc, 4 photo,
     * 5 video, 6 game, 7 rec round, 8 upload round, 9 upload audio, 10 choose sticker, 11 emoji seen.
     */
    public static boolean blockTyping(int action) {
        boolean typing = YundyConfig.shouldHideTyping();
        boolean recording = YundyConfig.shouldHideRecording();
        switch (action) {
            case 0: case 6: case 10: case 11:
                return typing;
            case 1: case 3: case 4: case 5: case 7: case 8: case 9:
                return recording;
            case 2:
                return typing && recording;
            default:
                return false;
        }
    }

    public static boolean blockRead() {
        return !isForced() && YundyConfig.shouldSkipReadReceipts();
    }

    public static boolean blockStoryView() {
        return YundyConfig.shouldSkipStoryViews();
    }

    public static boolean blockOnline() {
        return YundyConfig.shouldHideOnline();
    }

    public static void setGhost(boolean on) {
        YundyConfig.load();
        YundyConfig.ghostMode = on;
        YundyConfig.putBoolean("ghostMode", on);
    }
}
