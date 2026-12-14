package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.yundygram.plugins.PluginField;
import org.telegram.messenger.yundygram.plugins.PluginInfo;
import org.telegram.messenger.yundygram.plugins.YundyPlugins;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

/** One plugin: enable (with permission prompt), info, native settings, delete. */
public class YundyPluginActivity extends UniversalFragment {

    private static final int ID_ENABLE = 1;
    private static final int ID_DELETE = 2;
    private static final int ID_FIELD_BASE = 1000;

    private final String pluginId;
    private PluginInfo info;
    private List<PluginField> fields = new ArrayList<>();

    public YundyPluginActivity(String id) {
        this.pluginId = id;
    }

    @Override
    public boolean onFragmentCreate() {
        reload();
        return super.onFragmentCreate();
    }

    private void reload() {
        Utilities.globalQueue.postRunnable(() -> {
            PluginInfo found = null;
            for (PluginInfo p : YundyPlugins.host.list()) if (p.id.equals(pluginId)) found = p;
            List<PluginField> f = found != null && found.loaded ? YundyPlugins.host.fields(pluginId) : new ArrayList<>();
            final PluginInfo fi = found;
            AndroidUtilities.runOnUIThread(() -> {
                info = fi;
                fields = f;
                if (listView != null) listView.adapter.update(true);
            });
        });
    }

    @Override
    protected CharSequence getTitle() {
        return info != null && info.name != null ? info.name : pluginId;
    }

    private static String permName(String p) {
        switch (p) {
            case "messages.outgoing": return t("PermOutgoing");
            case "network": return t("PermNetwork");
            case "full_access": return t("PermFull");
            default: return p;
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (info == null) return;
        items.add(UItem.asCheck(ID_ENABLE, t("PluginEnable")).setChecked(info.enabled));
        StringBuilder sb = new StringBuilder();
        if (info.description != null) sb.append(info.description).append("\n\n");
        if (info.author != null) sb.append(t("PluginAuthor")).append(": ").append(info.author).append('\n');
        if (info.version != null) sb.append(t("PluginVersion")).append(": ").append(info.version).append('\n');
        sb.append(t("PluginPerms")).append(": ");
        if (info.permissions.isEmpty()) sb.append("—");
        for (int i = 0; i < info.permissions.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(permName(info.permissions.get(i)));
        }
        if (info.exteraFormat) sb.append("\n").append(t("PluginExtera"));
        if (info.error != null) sb.append("\n\n⚠ ").append(info.error);
        items.add(UItem.asShadow(sb.toString()));

        if (!fields.isEmpty()) {
            for (int i = 0; i < fields.size(); i++) {
                PluginField f = fields.get(i);
                int id = ID_FIELD_BASE + i;
                switch (f.type) {
                    case PluginField.HEADER: items.add(UItem.asHeader(f.title)); break;
                    case PluginField.SWITCH: items.add(UItem.asCheck(id, f.title).setChecked("true".equals(f.value))); break;
                    case PluginField.TEXT: items.add(UItem.asButton(id, f.title, f.value)); break;
                    case PluginField.ACTION: items.add(UItem.asButton(id, f.title).accent()); break;
                    default: items.add(UItem.asShadow(f.title)); break;
                }
            }
            items.add(UItem.asShadow(null));
        }
        items.add(UItem.asButton(ID_DELETE, R.drawable.msg_clear, t("PluginDelete")).red());
        items.add(UItem.asShadow(null));
    }

    private void setEnabled(boolean on) {
        Utilities.globalQueue.postRunnable(() -> {
            YundyPlugins.host.setEnabled(pluginId, on);
            reload();
        });
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (info == null) return;
        if (item.id == ID_ENABLE) {
            if (info.enabled) {
                setEnabled(false);
                return;
            }
            StringBuilder sb = new StringBuilder(t("PluginEnableConfirm"));
            for (String p : info.permissions) sb.append("\n• ").append(permName(p));
            if (info.permissions.isEmpty()) sb.append("\n• —");
            new AlertDialog.Builder(getContext(), getResourceProvider())
                    .setTitle(info.name)
                    .setMessage(sb.toString())
                    .setPositiveButton(t("PluginEnable"), (d, w) -> setEnabled(true))
                    .setNegativeButton("Cancel", null)
                    .show();
        } else if (item.id == ID_DELETE) {
            new AlertDialog.Builder(getContext(), getResourceProvider())
                    .setTitle(t("PluginDelete"))
                    .setMessage(info.name)
                    .setPositiveButton(t("PluginDelete"), (d, w) -> Utilities.globalQueue.postRunnable(() -> {
                        YundyPlugins.host.delete(pluginId);
                        AndroidUtilities.runOnUIThread(this::finishFragment);
                    }))
                    .setNegativeButton("Cancel", null)
                    .show();
        } else if (item.id >= ID_FIELD_BASE && item.id - ID_FIELD_BASE < fields.size()) {
            PluginField f = fields.get(item.id - ID_FIELD_BASE);
            if (f.type == PluginField.SWITCH) {
                String v = "true".equals(f.value) ? "false" : "true";
                f.value = v;
                listView.adapter.update(true);
                Utilities.globalQueue.postRunnable(() -> YundyPlugins.host.onField(pluginId, f.key, v));
            } else if (f.type == PluginField.ACTION) {
                Utilities.globalQueue.postRunnable(() -> {
                    YundyPlugins.host.onField(pluginId, f.key, null);
                    reload();
                });
            } else if (f.type == PluginField.TEXT) {
                EditText edit = new EditText(getContext());
                edit.setInputType(InputType.TYPE_CLASS_TEXT);
                edit.setText(f.value);
                edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
                FrameLayout frame = new FrameLayout(getContext());
                frame.addView(edit, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));
                new AlertDialog.Builder(getContext(), getResourceProvider())
                        .setTitle(f.title)
                        .setView(frame)
                        .setPositiveButton("OK", (d, w) -> {
                            String v = edit.getText().toString();
                            f.value = v;
                            listView.adapter.update(true);
                            Utilities.globalQueue.postRunnable(() -> YundyPlugins.host.onField(pluginId, f.key, v));
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
