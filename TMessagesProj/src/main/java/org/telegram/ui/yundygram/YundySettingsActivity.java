package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.yundygram.YundyBackup;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;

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
    private static final int ID_MEDIA = 4;
    private static final int ID_PLUGINS = 5;
    private static final int ID_ABOUT = 10;
    private static final int ID_CHANGELOG = 11;
    private static final int ID_UPDATES = 12;
    private static final int ID_AUTO_UPDATES = 13;
    private static final int ID_EXPORT = 20;
    private static final int ID_IMPORT = 21;

    private static final int REQUEST_EXPORT = 7401;
    private static final int REQUEST_IMPORT = 7402;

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
        items.add(SettingsActivity.SettingCell.Factory.of(ID_MEDIA, 0xFFFF9F0A, 0xFFC93400, R.drawable.settings_data, t("Media"), t("MediaInfo")));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_PLUGINS, 0xFF64D2FF, 0xFF0A84FF, R.drawable.settings_features, t("Plugins"), t("PluginsInfo")));
        items.add(UItem.asShadow(null));
        items.add(UItem.asCheck(ID_EXPERIMENTAL, t("ExperimentalEnable")).setChecked(YundyConfig.experimentalEnabled));
        items.add(UItem.asShadow(t("ExperimentalInfo")));
        items.add(UItem.asHeader(t("Backup")));
        items.add(UItem.asButton(ID_EXPORT, R.drawable.msg_download, t("BackupExport")));
        items.add(UItem.asButton(ID_IMPORT, R.drawable.msg_edit, t("BackupImport")));
        items.add(UItem.asShadow(t("BackupInfo")));
        items.add(UItem.asButton(ID_UPDATES, R.drawable.msg_download, t("CheckUpdates")));
        items.add(UItem.asCheck(ID_AUTO_UPDATES, t("AutoUpdates")).setChecked(YundyConfig.autoUpdates));
        items.add(UItem.asShadow(t("AutoUpdatesInfo")));
        items.add(UItem.asButton(ID_ABOUT, R.drawable.msg_info, t("About")));
        items.add(UItem.asButton(ID_CHANGELOG, R.drawable.msg_edit, t("Changelog")));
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
            case ID_PLUGINS:
                presentFragment(new YundyPluginsActivity());
                break;
            case ID_MEDIA:
                presentFragment(new YundyMediaActivity());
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
                Browser.openUrl(getContext(), RELEASES_URL);
                break;
            case ID_UPDATES:
                if (LaunchActivity.instance != null) {
                    LaunchActivity.instance.checkAppUpdate(true, new Browser.Progress());
                }
                break;
            case ID_AUTO_UPDATES:
                YundyConfig.autoUpdates = !YundyConfig.autoUpdates;
                YundyConfig.putBoolean("autoUpdates", YundyConfig.autoUpdates);
                listView.adapter.update(true);
                break;
            case ID_EXPORT: {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, "yundygram-settings.json");
                try { startActivityForResult(intent, REQUEST_EXPORT); } catch (Exception ignore) {}
                break;
            }
            case ID_IMPORT: {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try { startActivityForResult(intent, REQUEST_IMPORT); } catch (Exception ignore) {}
                break;
            }
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        if (requestCode == REQUEST_EXPORT || requestCode == REQUEST_IMPORT) {
            final boolean export = requestCode == REQUEST_EXPORT;
            Utilities.globalQueue.postRunnable(() -> {
                final boolean ok = export ? YundyBackup.export(uri) : YundyBackup.restore(uri);
                AndroidUtilities.runOnUIThread(() -> {
                    if (ok && !export) {
                        Theme.createCommonMessageResources();
                    }
                    if (listView != null) listView.adapter.update(true);
                    if (ok) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, t(export ? "BackupSaved" : "BackupRestored")).show();
                    } else {
                        BulletinFactory.of(this).createErrorBulletin(t("BackupError")).show();
                    }
                });
            });
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
