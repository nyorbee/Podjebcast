package de.danoeh.antennapod.ui.widget;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import java.util.ArrayList;
import java.util.List;

import de.danoeh.antennapod.model.feed.FeedItem;

/**
 * Supplies the rows (next episodes in the queue) of {@link UpNextWidget}.
 */
public class UpNextWidgetService extends RemoteViewsService {
    private static final int MAX_ITEMS = 20;

    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        int appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        return new Factory(getApplicationContext(), appWidgetId);
    }

    private static class Factory implements RemoteViewsFactory {
        private final Context context;
        private final int appWidgetId;
        private final List<FeedItem> items = new ArrayList<>();

        Factory(Context context, int appWidgetId) {
            this.context = context;
            this.appWidgetId = appWidgetId;
        }

        @Override
        public void onCreate() {
        }

        @Override
        public void onDataSetChanged() {
            // Runs on a binder thread, database access is fine here
            List<FeedItem> newItems = UpNextWidgetUpdater.loadUpNext(MAX_ITEMS);
            synchronized (items) {
                items.clear();
                items.addAll(newItems);
            }
        }

        @Override
        public void onDestroy() {
            synchronized (items) {
                items.clear();
            }
        }

        @Override
        public int getCount() {
            synchronized (items) {
                return items.size();
            }
        }

        @Override
        public RemoteViews getViewAt(int position) {
            FeedItem item;
            synchronized (items) {
                if (position < 0 || position >= items.size()) {
                    return null;
                }
                item = items.get(position);
            }
            RemoteViews row = UpNextWidgetUpdater.buildRow(context, item,
                    UpNextWidget.getStyle(context, appWidgetId));
            // Play button: play this episode. Rest of the row: open the queue.
            Intent play = new Intent();
            play.putExtra(UpNextWidgetUpdater.EXTRA_ACTION, UpNextWidgetUpdater.ACTION_PLAY);
            play.putExtra(UpNextWidgetUpdater.EXTRA_MEDIA_ID, item.getMedia().getId());
            row.setOnClickFillInIntent(R.id.upnextItemPlay, play);
            Intent openQueue = new Intent();
            openQueue.putExtra(UpNextWidgetUpdater.EXTRA_ACTION, UpNextWidgetUpdater.ACTION_OPEN_QUEUE);
            row.setOnClickFillInIntent(R.id.upnextItem, openQueue);
            return row;
        }

        @Override
        public RemoteViews getLoadingView() {
            return null;
        }

        @Override
        public int getViewTypeCount() {
            return 1;
        }

        @Override
        public long getItemId(int position) {
            synchronized (items) {
                if (position < 0 || position >= items.size()) {
                    return position;
                }
                return items.get(position).getId();
            }
        }

        @Override
        public boolean hasStableIds() {
            return true;
        }
    }
}
