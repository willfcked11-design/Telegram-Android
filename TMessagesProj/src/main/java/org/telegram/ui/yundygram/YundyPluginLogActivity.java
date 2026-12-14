package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.yundygram.plugins.YundyPlugins;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

/** Plugin execution log (newest first). */
public class YundyPluginLogActivity extends UniversalFragment {

    private static final int ID_CLEAR = 1;

    @Override
    protected CharSequence getTitle() {
        return t("PluginLog");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asButton(ID_CLEAR, R.drawable.msg_clear, t("PluginLogClear")).red());
        List<String> lines = YundyPlugins.getLog();
        TextView tv = new TextView(getContext());
        tv.setTextIsSelectable(true);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, getResourceProvider()));
        tv.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(12), AndroidUtilities.dp(16), AndroidUtilities.dp(12));
        tv.setText(lines.isEmpty() ? "—" : String.join("\n", lines));
        items.add(UItem.asCustom(tv));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CLEAR) {
            YundyPlugins.clearLog();
            listView.adapter.update(true);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
