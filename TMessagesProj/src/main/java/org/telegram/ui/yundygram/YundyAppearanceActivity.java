package org.telegram.ui.yundygram;

import static org.telegram.messenger.yundygram.YundyLang.t;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.yundygram.YundyConfig;
import org.telegram.messenger.yundygram.YundyFonts;
import org.telegram.messenger.yundygram.YundyGlass;
import org.telegram.messenger.yundygram.YundyTheme;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.Cells.ThemePreviewMessagesCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.Locale;

/** YundyGram → Appearance: Black Outline AMOLED, outline editor with live preview, fonts. */
public class YundyAppearanceActivity extends UniversalFragment {

    private static final int ID_APPLY = 1;
    private static final int ID_OUTLINE = 2;
    private static final int ID_TAILS = 3;
    private static final int ID_SEPARATE = 4;
    private static final int ID_COLOR_OUT = 5;
    private static final int ID_COLOR_IN = 6;
    private static final int ID_RESET = 7;
    private static final int ID_FONT = 8;
    private static final int ID_GLASS = 9;
    private static final int ID_REDUCE = 10;

    private static final int REQUEST_FONT = 7301;

    private static final int[] PALETTE = {
            0xFFFFFFFF, 0xFFAAAAAA, 0xFF0A84FF, 0xFF5E5CE6, 0xFFBF5AF2, 0xFFFF375F,
            0xFFFF453A, 0xFFFF9F0A, 0xFFFFD60A, 0xFF30D158, 0xFF64D2FF
    };

    private ThemePreviewMessagesCell previewCell;

    @Override
    public boolean onFragmentCreate() {
        YundyConfig.load();
        return super.onFragmentCreate();
    }

    @Override
    protected CharSequence getTitle() {
        return t("Appearance");
    }

    private View getPreview() {
        if (previewCell == null) {
            previewCell = new ThemePreviewMessagesCell(getContext(), parentLayout, 0);
            previewCell.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        if (previewCell.getParent() != null) {
            ((android.view.ViewGroup) previewCell.getParent()).removeView(previewCell);
        }
        return previewCell;
    }

    private void refreshPreview(boolean relayout) {
        if (previewCell == null) return;
        if (relayout) {
            ChatMessageCell[] cells = previewCell.getCells();
            for (ChatMessageCell c : cells) {
                if (c != null && c.getMessageObject() != null) {
                    c.getMessageObject().resetLayout();
                    c.requestLayout();
                }
            }
        }
        for (ChatMessageCell c : previewCell.getCells()) {
            if (c != null) c.invalidate();
        }
        previewCell.invalidate();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(t("Preview")));
        items.add(UItem.asCustom(getPreview()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("BlackOutline")));
        items.add(UItem.asButton(ID_APPLY, R.drawable.msg_palette, t("ApplyBlackOutline")).accent());
        items.add(UItem.asShadow(t("BlackOutlineInfo")));

        items.add(UItem.asHeader(t("Outline")));
        items.add(UItem.asCheck(ID_OUTLINE, t("OutlineEnable")).setChecked(YundyConfig.outlineEnabled));
        if (YundyConfig.outlineEnabled) {
            items.add(UItem.asHeader(t("OutlineWidth")));
            items.add(UItem.asIntSlideView(1, 1, Math.round(YundyConfig.outlineWidthDp * 2), 8,
                    v -> String.format(Locale.US, "%.1f dp", v / 2f),
                    v -> {
                        YundyConfig.outlineWidthDp = v / 2f;
                        YundyConfig.putFloat("outlineWidthDp", YundyConfig.outlineWidthDp);
                        refreshPreview(false);
                    }));
            items.add(UItem.asHeader(t("OutlineOpacity")));
            items.add(UItem.asIntSlideView(1, 0, Math.round(YundyConfig.outlineAlpha * 100 / 255f), 100,
                    v -> v + "%",
                    v -> {
                        YundyConfig.outlineAlpha = Math.round(v * 255 / 100f);
                        YundyConfig.putInt("outlineAlpha", YundyConfig.outlineAlpha);
                        refreshPreview(false);
                    }));
            items.add(UItem.asHeader(t("FillOpacity")));
            items.add(UItem.asIntSlideView(1, 0, Math.round(YundyConfig.fillAlpha * 100 / 255f), 100,
                    v -> v + "%",
                    v -> {
                        YundyConfig.fillAlpha = Math.round(v * 255 / 100f);
                        YundyConfig.putInt("fillAlpha", YundyConfig.fillAlpha);
                        refreshPreview(false);
                    }));
            items.add(UItem.asCheck(ID_TAILS, t("Tails")).setChecked(YundyConfig.bubbleTails));
            items.add(UItem.asCheck(ID_SEPARATE, t("Separate")).setChecked(YundyConfig.outlineSeparate));
            items.add(UItem.asButton(ID_COLOR_OUT, R.drawable.msg_palette,
                    YundyConfig.outlineSeparate ? t("OutlineColorOut") : t("OutlineColor"), hex(YundyConfig.outlineColorOut)));
            if (YundyConfig.outlineSeparate) {
                items.add(UItem.asButton(ID_COLOR_IN, R.drawable.msg_palette, t("OutlineColorIn"), hex(YundyConfig.outlineColorIn)));
            }
            items.add(UItem.asButton(ID_RESET, R.drawable.msg_clear, t("ResetOutline")).red());
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("CornerRadius")));
        items.add(UItem.asIntSlideView(1, 0, SharedConfig.bubbleRadius, 24,
                v -> v + " dp",
                v -> {
                    YundyTheme.setBubbleRadius(v);
                    refreshPreview(true);
                }));
        items.add(UItem.asHeader(t("TextSize")));
        items.add(UItem.asIntSlideView(1, 12, SharedConfig.fontSize, 30,
                v -> v + " sp",
                v -> {
                    if (v != SharedConfig.fontSize) {
                        SharedConfig.fontSize = v;
                        SharedConfig.fontSizeIsDefault = false;
                        MessagesController.getGlobalMainSettings().edit().putInt("fons_size", v).apply();
                        Theme.createCommonMessageResources();
                        refreshPreview(true);
                    }
                }));
        items.add(UItem.asButton(ID_FONT, R.drawable.msg_edit, t("Font"), YundyConfig.messageFontPath == null ? t("FontSystem") : t("FontCustom")));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("ChatListStyle")));
        items.add(UItem.asSlideView(new String[]{t("TwoLines"), t("ThreeLines")}, SharedConfig.useThreeLinesLayout ? 1 : 0,
                v -> SharedConfig.setUseThreeLinesLayout(v == 1)));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("LiquidGlass")));
        items.add(UItem.asCheck(ID_GLASS, t("LiquidGlassEnable")).setChecked(YundyGlass.isEnabled()).setEnabled(YundyGlass.supported()));
        items.add(UItem.asCheck(ID_REDUCE, t("ReduceEffects")).setChecked(YundyConfig.reduceEffects));
        items.add(UItem.asShadow(YundyGlass.supported() ? t("LiquidGlassInfo") : t("LiquidGlassUnsupported")));
    }

    private static String hex(int color) {
        return String.format(Locale.US, "#%06X", color & 0xFFFFFF);
    }

    private void toggle(String key, boolean value) {
        YundyConfig.putBoolean(key, value);
        listView.adapter.update(true);
        refreshPreview(true);
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_APPLY:
                if (YundyTheme.apply(true)) {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, t("BlackOutlineApplied")).show();
                }
                listView.adapter.update(true);
                refreshPreview(true);
                break;
            case ID_OUTLINE:
                YundyConfig.outlineEnabled = !YundyConfig.outlineEnabled;
                toggle("outlineEnabled", YundyConfig.outlineEnabled);
                break;
            case ID_TAILS:
                YundyConfig.bubbleTails = !YundyConfig.bubbleTails;
                toggle("bubbleTails", YundyConfig.bubbleTails);
                break;
            case ID_SEPARATE:
                YundyConfig.outlineSeparate = !YundyConfig.outlineSeparate;
                toggle("outlineSeparate", YundyConfig.outlineSeparate);
                break;
            case ID_COLOR_OUT:
                pickColor(YundyConfig.outlineColorOut, c -> {
                    YundyConfig.outlineColorOut = c;
                    YundyConfig.putInt("outlineColorOut", c);
                    if (!YundyConfig.outlineSeparate) {
                        YundyConfig.outlineColorIn = c;
                        YundyConfig.putInt("outlineColorIn", c);
                    }
                });
                break;
            case ID_COLOR_IN:
                pickColor(YundyConfig.outlineColorIn, c -> {
                    YundyConfig.outlineColorIn = c;
                    YundyConfig.putInt("outlineColorIn", c);
                });
                break;
            case ID_RESET:
                YundyTheme.resetOutline();
                listView.adapter.update(true);
                refreshPreview(true);
                break;
            case ID_FONT:
                chooseFont();
                break;
            case ID_GLASS:
                if (!YundyGlass.supported()) break;
                YundyGlass.setEnabled(!YundyGlass.isEnabled());
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, t("RestartHint")).show();
                break;
            case ID_REDUCE:
                YundyGlass.setReduceEffects(!YundyConfig.reduceEffects);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, t("RestartHint")).show();
                break;
        }
    }

    private interface ColorCallback {
        void set(int color);
    }

    private void pickColor(int current, ColorCallback cb) {
        CharSequence[] names = new CharSequence[PALETTE.length + 1];
        for (int i = 0; i < PALETTE.length; i++) {
            names[i] = hex(PALETTE[i]);
        }
        names[PALETTE.length] = t("Custom");
        new AlertDialog.Builder(getContext(), getResourceProvider())
                .setTitle(t("OutlineColor"))
                .setItems(names, (d, which) -> {
                    if (which < PALETTE.length) {
                        cb.set(PALETTE[which]);
                        listView.adapter.update(true);
                        refreshPreview(false);
                    } else {
                        askHex(current, cb);
                    }
                })
                .show();
    }

    private void askHex(int current, ColorCallback cb) {
        EditText edit = new EditText(getContext());
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        edit.setText(hex(current).substring(1));
        edit.setHint(t("Hex"));
        edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        FrameLayout frame = new FrameLayout(getContext());
        frame.addView(edit, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));
        new AlertDialog.Builder(getContext(), getResourceProvider())
                .setTitle(t("OutlineColor"))
                .setView(frame)
                .setPositiveButton("OK", (d, w) -> {
                    try {
                        String v = edit.getText().toString().trim().replace("#", "");
                        int c = Color.parseColor("#" + v);
                        if (v.length() <= 6) c |= 0xFF000000;
                        cb.set(c);
                        listView.adapter.update(true);
                        refreshPreview(false);
                    } catch (Exception ignore) {
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void chooseFont() {
        if (YundyConfig.messageFontPath != null) {
            new AlertDialog.Builder(getContext(), getResourceProvider())
                    .setTitle(t("Font"))
                    .setItems(new CharSequence[]{t("FontSystem"), t("FontPick")}, (d, which) -> {
                        if (which == 0) {
                            YundyFonts.resetFont();
                            Theme.createCommonMessageResources();
                            listView.adapter.update(true);
                            refreshPreview(true);
                        } else {
                            openFontPicker();
                        }
                    })
                    .show();
        } else {
            openFontPicker();
        }
    }

    private void openFontPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream", "font/*"});
            startActivityForResult(intent, REQUEST_FONT);
        } catch (Exception ignore) {
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_FONT && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            final android.net.Uri uri = data.getData();
            Utilities_globalQueue(() -> {
                boolean ok = YundyFonts.importFont(uri);
                AndroidUtilities.runOnUIThread(() -> {
                    if (ok) {
                        Theme.createCommonMessageResources();
                        if (listView != null) listView.adapter.update(true);
                        refreshPreview(true);
                    } else {
                        BulletinFactory.of(this).createErrorBulletin(t("FontError")).show();
                    }
                });
            });
        }
    }

    private static void Utilities_globalQueue(Runnable r) {
        org.telegram.messenger.Utilities.globalQueue.postRunnable(r);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
