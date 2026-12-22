package de.danoeh.antennapod.ui.screen.preferences;

import android.content.Context;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.storage.preferences.UserPreferences;

/**
 * Podjebcast: lets the user edit the steps of the automatic rewind after a pause.
 */
public class AutoRewindStepsDialog {
    private AutoRewindStepsDialog() {
    }

    public interface OnSavedListener {
        void onSaved();
    }

    public static void show(Context context, OnSavedListener listener) {
        double[][] steps = UserPreferences.getAutoRewindSteps();
        final int rows = steps[1].length;
        final EditText[] pauseFields = new EditText[rows - 1];
        final EditText[] rewindFields = new EditText[rows];

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(context, 24);
        content.setPadding(padH, dp(context, 8), padH, 0);

        TextView hint = new TextView(context);
        hint.setText(R.string.pref_auto_rewind_steps_hint);
        hint.setPadding(0, 0, 0, dp(context, 12));
        content.addView(hint);

        // Header row
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.addView(label(context, R.string.pref_auto_rewind_steps_pause_up_to, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(label(context, R.string.pref_auto_rewind_steps_rewind, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(header);

        for (int i = 0; i < rows; i++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            if (i < rows - 1) {
                pauseFields[i] = numberField(context, steps[0][i]);
                row.addView(pauseFields[i],
                        new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            } else {
                row.addView(label(context, R.string.pref_auto_rewind_steps_longer, false),
                        new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            }
            View spacer = new View(context);
            row.addView(spacer, new LinearLayout.LayoutParams(dp(context, 16), 1));
            rewindFields[i] = numberField(context, steps[1][i]);
            row.addView(rewindFields[i],
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            content.addView(row);
        }

        ScrollView scrollView = new ScrollView(context);
        scrollView.addView(content);

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.pref_auto_rewind_steps_title)
                .setView(scrollView)
                .setPositiveButton(android.R.string.ok, null)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.pref_auto_rewind_steps_defaults, null)
                .show();

        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            double[][] defaults = UserPreferences.parseAutoRewindSteps(UserPreferences.DEFAULT_AUTO_REWIND_STEPS);
            if (defaults == null || defaults[1].length != rows) {
                return;
            }
            for (int i = 0; i < rows; i++) {
                if (i < rows - 1) {
                    pauseFields[i].setText(format(defaults[0][i]));
                }
                rewindFields[i].setText(format(defaults[1][i]));
            }
        });
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            double[] pauses = new double[rows - 1];
            double[] rewinds = new double[rows];
            try {
                for (int i = 0; i < rows; i++) {
                    if (i < rows - 1) {
                        pauses[i] = parse(pauseFields[i]);
                    }
                    rewinds[i] = parse(rewindFields[i]);
                }
            } catch (NumberFormatException e) {
                Toast.makeText(context, R.string.pref_auto_rewind_steps_invalid, Toast.LENGTH_LONG).show();
                return;
            }
            String text = UserPreferences.formatAutoRewindSteps(pauses, rewinds);
            if (UserPreferences.parseAutoRewindSteps(text) == null) {
                Toast.makeText(context, R.string.pref_auto_rewind_steps_invalid, Toast.LENGTH_LONG).show();
                return;
            }
            UserPreferences.setAutoRewindSteps(pauses, rewinds);
            dialog.dismiss();
            if (listener != null) {
                listener.onSaved();
            }
        });
    }

    /** E.g. "≤1 min: 0.8 s · ≤60 min: 3 s · ≤1440 min: 10 s · longer: 20 s". */
    public static String getSummary(Context context) {
        double[][] steps = UserPreferences.getAutoRewindSteps();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < steps[1].length; i++) {
            if (i > 0) {
                sb.append(" · ");
            }
            if (i < steps[0].length) {
                sb.append("\u2264").append(format(steps[0][i])).append(" min");
            } else {
                sb.append(context.getString(R.string.pref_auto_rewind_steps_longer_short));
            }
            sb.append(": ").append(format(steps[1][i])).append(" s");
        }
        return sb.toString();
    }

    private static double parse(EditText field) {
        String text = field.getText().toString().trim().replace(',', '.');
        return Double.parseDouble(text);
    }

    private static String format(double value) {
        return UserPreferences.formatNumber(value);
    }

    private static EditText numberField(Context context, double value) {
        EditText field = new EditText(context);
        field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        field.setSingleLine(true);
        field.setText(format(value));
        field.setSelectAllOnFocus(true);
        return field;
    }

    private static TextView label(Context context, int textRes, boolean small) {
        TextView view = new TextView(context);
        view.setText(textRes);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, small ? 13 : 16);
        return view;
    }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics());
    }
}
