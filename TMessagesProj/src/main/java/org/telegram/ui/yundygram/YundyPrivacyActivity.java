package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.view.View;

import org.telegram.messenger.yundygram.YundyConfig;
import org.telegram.messenger.yundygram.YundyPrivacy;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** YundyGram → Privacy. All switches are client-side; limitations are shown at the bottom. */
public class YundyPrivacyActivity extends UniversalFragment {

    private static final int ID_GHOST = 1;
    private static final int ID_TYPING = 2;
    private static final int ID_RECORDING = 3;
    private static final int ID_READ = 4;
    private static final int ID_STORIES = 5;
    private static final int ID_ONLINE = 6;
    private static final int ID_QUICK = 7;

    @Override
    public boolean onFragmentCreate() {
        YundyConfig.load();
        return super.onFragmentCreate();
    }

    @Override
    protected CharSequence getTitle() {
        return t("Privacy");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        boolean g = YundyConfig.ghostMode;
        items.add(UItem.asCheck(ID_GHOST, t("GhostMode")).setChecked(g));
        items.add(UItem.asCheck(ID_QUICK, t("GhostQuick")).setChecked(YundyConfig.ghostQuickToggle));
        items.add(UItem.asShadow(t("GhostModeInfo")));
        items.add(UItem.asCheck(ID_TYPING, t("HideTyping")).setChecked(g || YundyConfig.hideTyping).setEnabled(!g));
        items.add(UItem.asCheck(ID_RECORDING, t("HideRecording")).setChecked(g || YundyConfig.hideRecording).setEnabled(!g));
        items.add(UItem.asCheck(ID_READ, t("NoReadReceipts")).setChecked(g || YundyConfig.noReadReceipts).setEnabled(!g));
        items.add(UItem.asCheck(ID_STORIES, t("NoStoryViews")).setChecked(g || YundyConfig.noStoryViews).setEnabled(!g));
        items.add(UItem.asCheck(ID_ONLINE, t("HideOnline")).setChecked(g || YundyConfig.hideOnline).setEnabled(!g));
        items.add(UItem.asShadow(t("PrivacyLimits")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id != ID_GHOST && item.id != ID_QUICK && YundyConfig.ghostMode) {
            return;
        }
        switch (item.id) {
            case ID_GHOST:
                YundyPrivacy.setGhost(!YundyConfig.ghostMode);
                break;
            case ID_QUICK:
                YundyConfig.ghostQuickToggle = !YundyConfig.ghostQuickToggle;
                YundyConfig.putBoolean("ghostQuickToggle", YundyConfig.ghostQuickToggle);
                break;
            case ID_TYPING:
                YundyConfig.hideTyping = !YundyConfig.hideTyping;
                YundyConfig.putBoolean("hideTyping", YundyConfig.hideTyping);
                break;
            case ID_RECORDING:
                YundyConfig.hideRecording = !YundyConfig.hideRecording;
                YundyConfig.putBoolean("hideRecording", YundyConfig.hideRecording);
                break;
            case ID_READ:
                YundyConfig.noReadReceipts = !YundyConfig.noReadReceipts;
                YundyConfig.putBoolean("noReadReceipts", YundyConfig.noReadReceipts);
                break;
            case ID_STORIES:
                YundyConfig.noStoryViews = !YundyConfig.noStoryViews;
                YundyConfig.putBoolean("noStoryViews", YundyConfig.noStoryViews);
                break;
            case ID_ONLINE:
                YundyConfig.hideOnline = !YundyConfig.hideOnline;
                YundyConfig.putBoolean("hideOnline", YundyConfig.hideOnline);
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
