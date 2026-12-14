package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.view.View;

import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.messenger.yundygram.YundyConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.SettingsActivity;

import java.util.ArrayList;

/** Settings → YundyGram (root screen). */
public class YundySettingsActivity extends UniversalFragment {

    public static final String RELEASES_URL = "https://github.com/willfcked11-design/telegram-android/releases";

    private static final int ID_APPEARANCE = 1;
    private static final int ID_PRIVACY = 2;
    private static final int ID_EXPERIMENTAL = 3;
    private static final int ID_ABOUT = 10;
    private static final int ID_CHANGELOG = 11;
    private static final int ID_UPDATES = 12;

    @Override
    public boolean onFragmentCreate() {
        YundyConfig.load();
        return super.onFragmentCreate();
    }

    @Override
    protected CharSequence getTitle() {
        return t("YundyGram");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(SettingsActivity.SettingCell.Factory.of(ID_APPEARANCE, 0xFF5E5CE6, 0xFF3634A3, R.drawable.settings_chat, t("Appearance"), t("AppearanceInfo")));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_PRIVACY, 0xFF30D158, 0xFF248A3D, R.drawable.settings_privacy, t("Privacy"), t("PrivacyInfo")));
        items.add(UItem.asShadow(null));
        items.add(UItem.asCheck(ID_EXPERIMENTAL, t("ExperimentalEnable")).setChecked(YundyConfig.experimentalEnabled));
        items.add(UItem.asShadow(t("ExperimentalInfo")));
        items.add(UItem.asButton(ID_ABOUT, R.drawable.msg_info, t("About")));
        items.add(UItem.asButton(ID_CHANGELOG, R.drawable.msg_edit, t("Changelog")));
        items.add(UItem.asButton(ID_UPDATES, R.drawable.msg_download, t("CheckUpdates")));
        items.add(UItem.asShadow(BuildVars.YG_OWN_API_KEY ? null : t("ApiKeyWarning")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_APPEARANCE:
                presentFragment(new YundyAppearanceActivity());
                break;
            case ID_PRIVACY:
                presentFragment(new YundyPrivacyActivity());
                break;
            case ID_EXPERIMENTAL:
                YundyConfig.experimentalEnabled = !YundyConfig.experimentalEnabled;
                YundyConfig.putBoolean("experimentalEnabled", YundyConfig.experimentalEnabled);
                listView.adapter.update(true);
                break;
            case ID_ABOUT:
                new AlertDialog.Builder(getContext(), getResourceProvider())
                        .setTitle("YundyGram " + BuildVars.BUILD_VERSION_STRING)
                        .setMessage(t("AboutText"))
                        .setPositiveButton("OK", null)
                        .show();
                break;
            case ID_CHANGELOG:
            case ID_UPDATES:
                Browser.openUrl(getContext(), RELEASES_URL);
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
