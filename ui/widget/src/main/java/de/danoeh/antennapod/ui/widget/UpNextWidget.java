package de.danoeh.antennapod.ui.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

/**
 * Podjebcast: "Pocket Casts style" widget - current episode with big buttons
 * and the list of the next episodes in the queue.
 */
public class UpNextWidget extends AppWidgetProvider {
    private static final String KEY_ENABLED = "UpNextWidgetEnabled";
    /** Per widget id: true = scrollable list of all next episodes, false = only as many as fit. */
    public static final String KEY_SCROLLABLE = "upnext_scrollable_";
    /** Per widget id: opacity of the background in percent (0 = fully transparent). */
    public static final String KEY_OPACITY = "upnext_opacity_";
    /** Per widget id: color of the button icons (ARGB). */
    public static final String KEY_ICON_COLOR = "upnext_icon_color_";
    /** Per widget id: dark tiles behind the buttons (true) or bigger outline icons without tiles (false). */
    public static final String KEY_BUTTON_BACKGROUND = "upnext_button_background_";
    /** Per widget id: episode titles in the icon color. */
    public static final String KEY_TITLE_ACCENT = "upnext_title_accent_";
    public static final int DEFAULT_ICON_COLOR = 0xFFC5CEDB;
    public static final int DEFAULT_TITLE_COLOR = 0xFFC5CEDB;

    /** Look of one widget. */
    public static class Style {
        public final int iconColor;
        public final boolean buttonBackground;
        public final boolean titleAccent;

        Style(int iconColor, boolean buttonBackground, boolean titleAccent) {
            this.iconColor = iconColor;
            this.buttonBackground = buttonBackground;
            this.titleAccent = titleAccent;
        }

        public int titleColor() {
            return titleAccent ? iconColor : DEFAULT_TITLE_COLOR;
        }
    }

    public static Style getStyle(Context context, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE);
        return new Style(prefs.getInt(KEY_ICON_COLOR + appWidgetId, DEFAULT_ICON_COLOR),
                prefs.getBoolean(KEY_BUTTON_BACKGROUND + appWidgetId, true),
                prefs.getBoolean(KEY_TITLE_ACCENT + appWidgetId, false));
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        setEnabled(context, true);
        WidgetUpdaterWorker.enqueueWork(context);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        setEnabled(context, true);
        WidgetUpdaterWorker.enqueueWork(context);
        notifyQueueChanged(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        WidgetUpdaterWorker.enqueueWork(context);
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        SharedPreferences.Editor editor =
                context.getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE).edit();
        for (int id : appWidgetIds) {
            editor.remove(KEY_SCROLLABLE + id);
            editor.remove(KEY_OPACITY + id);
            editor.remove(KEY_ICON_COLOR + id);
            editor.remove(KEY_BUTTON_BACKGROUND + id);
            editor.remove(KEY_TITLE_ACCENT + id);
        }
        editor.apply();
        super.onDeleted(context, appWidgetIds);
    }

    public static boolean isScrollable(Context context, int appWidgetId) {
        return context.getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_SCROLLABLE + appWidgetId, true);
    }

    public static int getOpacity(Context context, int appWidgetId) {
        return context.getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_OPACITY + appWidgetId, 100);
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        setEnabled(context, false);
    }

    public static boolean isEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_ENABLED, false);
    }

    private static void setEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PlayerWidget.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    static int[] getWidgetIds(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        return manager.getAppWidgetIds(new ComponentName(context, UpNextWidget.class));
    }

    /**
     * Reloads the list of the next episodes. Cheap to call, safe from any thread.
     */
    @SuppressWarnings("deprecation")
    public static void notifyQueueChanged(Context context) {
        if (!isEnabled(context)) {
            return;
        }
        int[] ids = getWidgetIds(context);
        if (ids.length == 0) {
            return;
        }
        List<Integer> scrollableIds = new ArrayList<>();
        for (int id : ids) {
            if (isScrollable(context, id)) {
                scrollableIds.add(id);
            }
        }
        if (!scrollableIds.isEmpty()) {
            int[] listIds = new int[scrollableIds.size()];
            for (int i = 0; i < listIds.length; i++) {
                listIds[i] = scrollableIds.get(i);
            }
            AppWidgetManager.getInstance(context).notifyAppWidgetViewDataChanged(listIds, R.id.upnextList);
        }
        UpNextWidgetUpdater.onQueueChanged(context);
    }
}
