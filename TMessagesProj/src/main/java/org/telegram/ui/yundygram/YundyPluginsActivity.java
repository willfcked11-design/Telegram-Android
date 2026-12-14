package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.yundygram.plugins.PluginInfo;
import org.telegram.messenger.yundygram.plugins.YundyPlugins;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

/** YundyGram → Plugins. */
public class YundyPluginsActivity extends UniversalFragment {

    private static final int ID_INSTALL = 1;
    private static final int ID_SAFE = 2;
    private static final int ID_LOG = 3;
    private static final int ID_DOCS = 4;
    private static final int ID_PLUGIN_BASE = 1000;
    private static final int REQUEST_PLUGIN = 7501;

    public static final String DOCS_URL = "https://github.com/willfcked11-design/telegram-android/blob/yundygram-dev/plugins-sdk/README.md";

    private List<PluginInfo> plugins = new ArrayList<>();

    @Override
    public boolean onFragmentCreate() {
        reload();
        return super.onFragmentCreate();
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        if (!YundyPlugins.isSupported()) return;
        Utilities.globalQueue.postRunnable(() -> {
            List<PluginInfo> list = YundyPlugins.host.list();
            AndroidUtilities.runOnUIThread(() -> {
                plugins = list;
                if (listView != null) listView.adapter.update(true);
            });
        });
    }

    @Override
    protected CharSequence getTitle() {
        return t("Plugins");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (!YundyPlugins.isSupported()) {
            items.add(UItem.asShadow(t("PluginsUnsupported")));
            return;
        }
        items.add(UItem.asCheck(ID_SAFE, t("SafeMode")).setChecked(YundyPlugins.isSafeMode()));
        items.add(UItem.asShadow(t("SafeModeInfo")));
        items.add(UItem.asButton(ID_INSTALL, R.drawable.msg_filled_plus, t("PluginInstall")).accent());
        items.add(UItem.asShadow(t("PluginWarning")));
        if (!plugins.isEmpty()) {
            items.add(UItem.asHeader(t("PluginsInstalled")));
            for (int i = 0; i < plugins.size(); i++) {
                PluginInfo p = plugins.get(i);
                String state = p.error != null ? "⚠ " + t("PluginError") : (p.enabled ? (YundyPlugins.isSafeMode() ? t("PluginSafeOff") : "✓ " + t("PluginOn")) : t("PluginOff"));
                items.add(UItem.asButton(ID_PLUGIN_BASE + i, R.drawable.msg_bots, p.name + (p.version != null ? "  " + p.version : ""), state));
            }
            items.add(UItem.asShadow(null));
        }
        items.add(UItem.asButton(ID_LOG, R.drawable.msg_edit, t("PluginLog")));
        items.add(UItem.asButton(ID_DOCS, R.drawable.msg_info, t("PluginDocs")));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_PLUGIN_BASE && item.id - ID_PLUGIN_BASE < plugins.size()) {
            presentFragment(new YundyPluginActivity(plugins.get(item.id - ID_PLUGIN_BASE).id));
            return;
        }
        switch (item.id) {
            case ID_SAFE:
                YundyPlugins.setSafeMode(!YundyPlugins.isSafeMode());
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, t("RestartHint")).show();
                break;
            case ID_INSTALL: {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try { startActivityForResult(intent, REQUEST_PLUGIN); } catch (Exception ignore) {}
                break;
            }
            case ID_LOG:
                presentFragment(new YundyPluginLogActivity());
                break;
            case ID_DOCS:
                org.telegram.messenger.browser.Browser.openUrl(getContext(), DOCS_URL);
                break;
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PLUGIN || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        Utilities.globalQueue.postRunnable(() -> {
            String err = YundyPlugins.host.install(uri);
            AndroidUtilities.runOnUIThread(() -> {
                if (err == null) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, t("PluginInstalled")).show();
                } else {
                    BulletinFactory.of(this).createErrorBulletin(err).show();
                }
                reload();
            });
        });
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
