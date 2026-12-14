package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.view.View;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.yundygram.YundyConfig;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.DataSettingsActivity;
import org.telegram.ui.LiteModeSettingsActivity;
import org.telegram.ui.ReactionsDoubleTapManageActivity;
import org.telegram.ui.ThemeActivity;

import java.util.ArrayList;

/** YundyGram → Media & interface. Reuses upstream screens where Telegram already has the feature. */
public class YundyMediaActivity extends UniversalFragment {

    private static final int ID_PHOTO_HD = 1;
    private static final int ID_VIDEO_MAX = 2;
    private static final int ID_ANIMATIONS = 3;
    private static final int ID_HIDE_PROMO = 4;
    private static final int ID_AUTODOWNLOAD = 10;
    private static final int ID_POWER = 11;
    private static final int ID_SWIPES = 12;
    private static final int ID_DOUBLE_TAP = 13;

    @Override
    public boolean onFragmentCreate() {
        YundyConfig.load();
        return super.onFragmentCreate();
    }

    @Override
    protected CharSequence getTitle() {
        return t("Media");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(t("Photos")));
        items.add(UItem.asCheck(ID_PHOTO_HD, t("PhotoHdDefault")).setChecked(SharedConfig.photoHighQualityDefault));
        items.add(UItem.asHeader(t("PhotoJpeg")));
        items.add(UItem.asIntSlideView(1, 70, YundyConfig.photoQuality, 100,
                v -> v + "%",
                v -> {
                    YundyConfig.photoQuality = v;
                    YundyConfig.putInt("photoQuality", v);
                }));
        items.add(UItem.asShadow(t("PhotoInfo")));

        items.add(UItem.asHeader(t("Videos")));
        items.add(UItem.asCheck(ID_VIDEO_MAX, t("VideoMax")).setChecked(YundyConfig.videoMax));
        items.add(UItem.asShadow(t("VideoInfo")));

        items.add(UItem.asHeader(t("Interface")));
        items.add(UItem.asCheck(ID_ANIMATIONS, t("Animations")).setChecked(SharedConfig.animationsEnabled()));
        items.add(UItem.asCheck(ID_HIDE_PROMO, t("HidePromo")).setChecked(YundyConfig.hidePromo));
        items.add(UItem.asShadow(t("HidePromoInfo")));

        items.add(UItem.asButton(ID_AUTODOWNLOAD, R.drawable.msg_download_settings, t("AutoDownload")));
        items.add(UItem.asButton(ID_POWER, R.drawable.msg_settings, t("PowerAnimations")));
        items.add(UItem.asButton(ID_SWIPES, R.drawable.msg_customize, t("Swipes")));
        items.add(UItem.asButton(ID_DOUBLE_TAP, R.drawable.msg_edit, t("DoubleTap")));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_PHOTO_HD:
                SharedConfig.photoHighQualityDefault = !SharedConfig.photoHighQualityDefault;
                MessagesController.getGlobalMainSettings().edit().putBoolean("photoHighQualityDefault", SharedConfig.photoHighQualityDefault).apply();
                break;
            case ID_VIDEO_MAX:
                YundyConfig.videoMax = !YundyConfig.videoMax;
                YundyConfig.putBoolean("videoMax", YundyConfig.videoMax);
                break;
            case ID_ANIMATIONS: {
                boolean on = !SharedConfig.animationsEnabled();
                SharedConfig.setAnimationsEnabled(on);
                MessagesController.getGlobalMainSettings().edit().putBoolean("view_animations", on).apply();
                break;
            }
            case ID_HIDE_PROMO:
                YundyConfig.hidePromo = !YundyConfig.hidePromo;
                YundyConfig.putBoolean("hidePromo", YundyConfig.hidePromo);
                break;
            case ID_AUTODOWNLOAD:
                presentFragment(new DataSettingsActivity());
                return;
            case ID_POWER:
                presentFragment(new LiteModeSettingsActivity());
                return;
            case ID_SWIPES:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                return;
            case ID_DOUBLE_TAP:
                presentFragment(new ReactionsDoubleTapManageActivity());
                return;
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
