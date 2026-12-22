package de.danoeh.antennapod.ui.widget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Locale;

import de.danoeh.antennapod.ui.common.ToolbarActivity;

/**
 * Podjebcast: settings of the "up next" widget, shown when it is added (and when it is reconfigured).
 */
public class UpNextWidgetConfigActivity extends ToolbarActivity {
    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.widget_settings);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            appWidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        Intent resultValue = new Intent();
        resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        setResult(Activity.RESULT_CANCELED, resultValue);
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);

        CheckBox scrollable = new CheckBox(this);
        scrollable.setText(R.string.upnext_widget_scrollable_title);
        scrollable.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        scrollable.setChecked(UpNextWidget.isScrollable(this, appWidgetId));
        root.addView(scrollable);

        TextView summary = new TextView(this);
        summary.setText(R.string.upnext_widget_scrollable_sum);
        summary.setPadding(dp(32), 0, 0, dp(24));
        root.addView(summary);

        // Background opacity: 0% = fully transparent, 100% = solid
        LinearLayout opacityRow = new LinearLayout(this);
        opacityRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView opacityLabel = new TextView(this);
        opacityLabel.setText(R.string.widget_opacity);
        opacityLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        opacityRow.addView(opacityLabel, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView opacityValue = new TextView(this);
        opacityValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        opacityRow.addView(opacityValue);
        root.addView(opacityRow);

        SeekBar opacity = new SeekBar(this);
        opacity.setMax(100);
        opacity.setProgress(UpNextWidget.getOpacity(this, appWidgetId));
        opacityValue.setText(String.format(Locale.getDefault(), "%d%%", opacity.getProgress()));
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                opacityValue.setText(String.format(Locale.getDefault(), "%d%%", progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        seekParams.setMargins(0, dp(8), 0, dp(24));
        root.addView(opacity, seekParams);

        // Look of the buttons
        UpNextWidget.Style style = UpNextWidget.getStyle(this, appWidgetId);

        TextView colorLabel = new TextView(this);
        colorLabel.setText(R.string.upnext_widget_icon_color);
        colorLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        root.addView(colorLabel);

        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorRow.setGravity(Gravity.CENTER_VERTICAL);
        View swatch = new View(this);
        GradientDrawable swatchShape = new GradientDrawable();
        swatchShape.setCornerRadius(dp(8));
        swatchShape.setStroke(dp(1), 0xFF808080);
        swatch.setBackground(swatchShape);
        colorRow.addView(swatch, new LinearLayout.LayoutParams(dp(36), dp(36)));
        EditText colorInput = new EditText(this);
        colorInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        colorInput.setSingleLine(true);
        colorInput.setText(String.format("#%06X", style.iconColor & 0xFFFFFF));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        inputParams.setMargins(dp(12), 0, 0, 0);
        colorRow.addView(colorInput, inputParams);
        root.addView(colorRow);

        Runnable updateSwatch = () -> {
            Integer color = parseColor(colorInput.getText().toString());
            swatchShape.setColor(color != null ? color : Color.TRANSPARENT);
        };
        updateSwatch.run();
        colorInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateSwatch.run();
            }
        });

        // Quick choices
        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        String[][] presetColors = {
                {getString(R.string.upnext_widget_color_default), "#C5CEDB"},
                {getString(R.string.upnext_widget_color_blue), "#2196F3"},
                {getString(R.string.upnext_widget_color_white), "#FFFFFF"}};
        for (String[] preset : presetColors) {
            Button button = new Button(this);
            button.setText(preset[0]);
            button.setAllCaps(false);
            button.setOnClickListener(v -> colorInput.setText(preset[1]));
            presets.addView(button, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams presetParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        presetParams.setMargins(0, 0, 0, dp(8));
        root.addView(presets, presetParams);

        CheckBox titleAccent = new CheckBox(this);
        titleAccent.setText(R.string.upnext_widget_title_accent);
        titleAccent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleAccent.setChecked(style.titleAccent);
        root.addView(titleAccent);

        CheckBox buttonBackground = new CheckBox(this);
        buttonBackground.setText(R.string.upnext_widget_button_background_title);
        buttonBackground.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        buttonBackground.setChecked(style.buttonBackground);
        root.addView(buttonBackground);

        TextView buttonBackgroundSummary = new TextView(this);
        buttonBackgroundSummary.setText(R.string.upnext_widget_button_background_sum);
        buttonBackgroundSummary.setPadding(dp(32), 0, 0, dp(24));
        root.addView(buttonBackgroundSummary);

        Button create = new Button(this);
        create.setText(R.string.widget_create_button);
        create.setOnClickListener(v -> {
            Integer iconColor = parseColor(colorInput.getText().toString());
            if (iconColor == null) {
                Toast.makeText(this, R.string.upnext_widget_color_invalid, Toast.LENGTH_LONG).show();
                return;
            }
            prefs.edit()
                    .putInt(UpNextWidget.KEY_ICON_COLOR + appWidgetId, iconColor)
                    .putBoolean(UpNextWidget.KEY_TITLE_ACCENT + appWidgetId, titleAccent.isChecked())
                    .putBoolean(UpNextWidget.KEY_BUTTON_BACKGROUND + appWidgetId, buttonBackground.isChecked())
                    .putBoolean(UpNextWidget.KEY_SCROLLABLE + appWidgetId, scrollable.isChecked())
                    .putInt(UpNextWidget.KEY_OPACITY + appWidgetId, opacity.getProgress())
                    .apply();
            Intent result = new Intent();
            result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            setResult(Activity.RESULT_OK, result);
            finish();
            WidgetUpdaterWorker.enqueueWork(this);
            UpNextWidget.notifyQueueChanged(this);
        });
        root.addView(create, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(root);
        setContentView(scrollView);
    }

    /** "#2196F3", "2196f3" or "#AARRGGBB"; null if not a color. */
    private static Integer parseColor(String text) {
        String value = text.trim();
        if (!value.startsWith("#")) {
            value = "#" + value;
        }
        if (value.length() != 7 && value.length() != 9) {
            return null;
        }
        try {
            int color = Color.parseColor(value);
            return value.length() == 7 ? (color | 0xFF000000) : color;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
