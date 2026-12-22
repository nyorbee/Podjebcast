package de.danoeh.antennapod.ui.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.util.ArrayMap;
import android.util.Log;
import android.util.SizeF;
import android.view.View;
import android.widget.RemoteViews;

import androidx.media3.common.Player;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.preferences.PlaybackPreferences;

import de.danoeh.antennapod.model.feed.FeedMedia;
import de.danoeh.antennapod.playback.base.PlayerStatus;
import de.danoeh.antennapod.ui.appstartintent.MainActivityStarter;
import de.danoeh.antennapod.ui.appstartintent.MediaButtonStarter;
import de.danoeh.antennapod.ui.episodes.ImageResourceUtils;
import de.danoeh.antennapod.ui.episodes.TimeSpeedConverter;

/**
 * Draws {@link UpNextWidget}.
 */
public abstract class UpNextWidgetUpdater {
    private static final String TAG = "UpNextWidgetUpdater";
    public static final String EXTRA_MEDIA_ID = "pl.nyorbee.podjebcast.EXTRA_MEDIA_ID";
    public static final String EXTRA_ACTION = "pl.nyorbee.podjebcast.EXTRA_WIDGET_ACTION";
    public static final String ACTION_PLAY = "play";
    public static final String ACTION_OPEN_QUEUE = "open_queue";
    /** Lives in the app module (which depends on this module), so referenced by name. */
    private static final String ACTION_ACTIVITY = "de.danoeh.antennapod.activity.WidgetActionActivity";

    private static long lastMediaId = Long.MIN_VALUE;
    private static WidgetUpdater.WidgetState lastState = null;
    private static final long STATIC_CACHE_MS = 15000;
    private static final int MAX_STATIC_ROWS = 4;
    /** Padding (2 x 12dp), header (112dp) and the gap above the list (4dp). */
    private static final float STATIC_HEADER_DP = 24 + 112 + 4;
    private static final float STATIC_ROW_DP = 72;
    private static List<FeedItem> cachedUpNext = null;
    /** Thumbnails of one redraw, so the size variants share the same bitmaps. */
    private static final Map<Long, Bitmap> thumbnails = new ArrayMap<>();
    private static long cachedUpNextTime = 0;

    /** The queue changed: forget the cached rows and redraw widgets that use fixed rows. */
    static void onQueueChanged(Context context) {
        synchronized (UpNextWidgetUpdater.class) {
            cachedUpNext = null;
        }
        final WidgetUpdater.WidgetState state = lastState;
        for (int id : UpNextWidget.getWidgetIds(context)) {
            if (!UpNextWidget.isScrollable(context, id)) {
                if (state == null) {
                    // Nothing drawn by this process yet (e.g. the app was restarted in the background)
                    WidgetUpdaterWorker.enqueueWork(context);
                } else {
                    new Thread(() -> update(context.getApplicationContext(), state)).start();
                }
                return;
            }
        }
    }

    /** Cached, because the widget is redrawn every second while playing. */
    private static synchronized List<FeedItem> loadUpNextCached(int max) {
        long now = System.currentTimeMillis();
        if (cachedUpNext == null || now - cachedUpNextTime > STATIC_CACHE_MS || cachedUpNext.size() < max) {
            cachedUpNext = loadUpNext(Math.max(max, 6));
            cachedUpNextTime = now;
        }
        return cachedUpNext.subList(0, Math.min(max, cachedUpNext.size()));
    }

    @SuppressWarnings("deprecation")
    static void update(Context context, WidgetUpdater.WidgetState state) {
        if (!UpNextWidget.isEnabled(context)) {
            return;
        }
        int[] ids = UpNextWidget.getWidgetIds(context);
        if (ids.length == 0) {
            return;
        }
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        FeedMedia media = state.media;
        lastState = state;
        synchronized (thumbnails) {
            thumbnails.clear();
        }

        PendingIntent openApp;
        if (media == null) {
            openApp = PendingIntent.getActivity(context, R.id.pending_intent_upnext_open_app,
                    new MainActivityStarter(context).withClearBackStack().getIntent(),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        } else {
            openApp = new MainActivityStarter(context).withOpenPlayer().withClearBackStack().getPendingIntent();
        }

        Bitmap cover = null;
        if (media != null) {
            int size = context.getResources().getDimensionPixelSize(R.dimen.upnext_header_cover);
            cover = loadCover(context, size, media);
        }

        for (int id : ids) {
            boolean scrollable = UpNextWidget.isScrollable(context, id);
            UpNextWidget.Style style = UpNextWidget.getStyle(context, id);
            if (!scrollable && Build.VERSION.SDK_INT >= 31) {
                // One variant per number of rows; the launcher shows the biggest one that really fits,
                // so a row is never cut in half
                Map<SizeF, RemoteViews> variants = new ArrayMap<>();
                for (int rows = 0; rows <= MAX_STATIC_ROWS; rows++) {
                    float heightDp = rows == 0 ? 1f : STATIC_HEADER_DP + rows * STATIC_ROW_DP;
                    variants.put(new SizeF(1f, heightDp), buildViews(context, state, cover, openApp, id,
                            false, style, rows));
                }
                manager.updateAppWidget(id, new RemoteViews(variants));
            } else {
                int rowCount = scrollable ? 0 : getStaticRowCount(manager, id);
                manager.updateAppWidget(id, buildViews(context, state, cover, openApp, id,
                        scrollable, style, rowCount));
            }
        }

        long mediaId = media != null ? media.getId() : -1;
        if (mediaId != lastMediaId) {
            // The currently playing episode is not shown in the list, so the list changes with it
            lastMediaId = mediaId;
            synchronized (UpNextWidgetUpdater.class) {
                cachedUpNext = null;
            }
            UpNextWidget.notifyQueueChanged(context);
        }
    }

    private static RemoteViews buildViews(Context context, WidgetUpdater.WidgetState state, Bitmap cover,
                                          PendingIntent openApp, int id, boolean scrollable,
                                          UpNextWidget.Style style, int rowCount) {
        FeedMedia media = state.media;
        RemoteViews views = new RemoteViews(context.getPackageName(),
                scrollable ? R.layout.upnext_widget : R.layout.upnext_widget_static);
        applyHeaderStyle(context, views, style);
        views.setOnClickPendingIntent(R.id.upnextCover, openApp);
        views.setOnClickPendingIntent(R.id.upnextAppIcon, openApp);

        if (media != null) {
            views.setTextViewText(R.id.upnextTitle, media.getEpisodeTitle());
            views.setViewVisibility(R.id.upnextTimeLeft, View.VISIBLE);
            views.setTextViewText(R.id.upnextTimeLeft,
                    getTimeLeftText(context, state.position, state.duration, state.playbackSpeed));
            if (cover != null) {
                views.setImageViewBitmap(R.id.upnextCover, cover);
            } else {
                views.setImageViewResource(R.id.upnextCover, R.mipmap.ic_launcher);
            }
            boolean playing = state.status == PlayerStatus.PLAYING;
            views.setImageViewResource(R.id.upnextPlay, style.buttonBackground
                    ? (playing ? R.drawable.upnext_ic_pause : R.drawable.upnext_ic_play)
                    : (playing ? R.drawable.upnext_ic_pause_outline : R.drawable.upnext_ic_play_outline));
            views.setContentDescription(R.id.upnextPlay,
                    context.getString(playing ? R.string.pause_label : R.string.play_label));
            views.setOnClickPendingIntent(R.id.upnextPlay,
                    MediaButtonStarter.createPendingIntent(context, Player.COMMAND_PLAY_PAUSE));
            views.setOnClickPendingIntent(R.id.upnextRewind,
                    MediaButtonStarter.createPendingIntent(context, Player.COMMAND_SEEK_BACK));
            views.setOnClickPendingIntent(R.id.upnextForward,
                    MediaButtonStarter.createPendingIntent(context, Player.COMMAND_SEEK_FORWARD));
        } else {
            views.setTextViewText(R.id.upnextTitle, context.getString(R.string.no_media_playing_label));
            views.setViewVisibility(R.id.upnextTimeLeft, View.GONE);
            views.setImageViewResource(R.id.upnextCover, R.mipmap.ic_launcher);
            views.setImageViewResource(R.id.upnextPlay, style.buttonBackground
                    ? R.drawable.upnext_ic_play : R.drawable.upnext_ic_play_outline);
            views.setOnClickPendingIntent(R.id.upnextPlay, openApp);
            views.setOnClickPendingIntent(R.id.upnextRewind, openApp);
            views.setOnClickPendingIntent(R.id.upnextForward, openApp);
        }

        views.setInt(R.id.upnextBackground, "setImageAlpha",
                Math.round(UpNextWidget.getOpacity(context, id) * 255 / 100f));

        if (scrollable) {
            // Scrollable list of the next episodes
            Intent serviceIntent = new Intent(context, UpNextWidgetService.class);
            serviceIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            serviceIntent.setData(Uri.parse(serviceIntent.toUri(Intent.URI_INTENT_SCHEME)));
            views.setRemoteAdapter(R.id.upnextList, serviceIntent);
            views.setEmptyView(R.id.upnextList, R.id.upnextEmpty);
            views.setPendingIntentTemplate(R.id.upnextList, createPlayTemplate(context));
        } else {
            // Fixed rows: only as many episodes as fit into the widget
            views.removeAllViews(R.id.upnextStatic);
            List<FeedItem> upNext = loadUpNextCached(rowCount);
            for (FeedItem item : upNext) {
                views.addView(R.id.upnextStatic, buildStaticRow(context, item, style));
            }
            views.setViewVisibility(R.id.upnextEmpty, upNext.isEmpty() ? View.VISIBLE : View.GONE);
        }

        return views;
    }

    private static void applyHeaderStyle(Context context, RemoteViews views, UpNextWidget.Style style) {
        views.setTextColor(R.id.upnextTitle, style.titleColor());
        views.setImageViewResource(R.id.upnextRewind,
                style.buttonBackground ? R.drawable.upnext_ic_replay : R.drawable.upnext_ic_replay_outline);
        views.setImageViewResource(R.id.upnextForward,
                style.buttonBackground ? R.drawable.upnext_ic_forward : R.drawable.upnext_ic_forward_outline);
        styleButton(context, views, R.id.upnextRewind, style, 12, 8);
        styleButton(context, views, R.id.upnextPlay, style, 16, 2);
        styleButton(context, views, R.id.upnextForward, style, 12, 8);
    }

    /**
     * Icon color, and either a dark tile with a smaller icon or no tile with a bigger icon.
     */
    private static void styleButton(Context context, RemoteViews views, int viewId, UpNextWidget.Style style,
                                    int paddingWithTileDp, int paddingWithoutTileDp) {
        views.setInt(viewId, "setColorFilter", style.iconColor);
        views.setInt(viewId, "setBackgroundResource", style.buttonBackground ? R.drawable.upnext_widget_button : 0);
        int padding = Math.round((style.buttonBackground ? paddingWithTileDp : paddingWithoutTileDp)
                * context.getResources().getDisplayMetrics().density);
        views.setViewPadding(viewId, padding, padding, padding, padding);
    }

    /** Next episodes in the queue (without the one that is playing). Call from a background thread. */
    static List<FeedItem> loadUpNext(int max) {
        List<FeedItem> result = new ArrayList<>();
        try {
            long currentMediaId = PlaybackPreferences.getCurrentlyPlayingFeedMediaId();
            for (FeedItem item : DBReader.getQueue()) {
                FeedMedia media = item.getMedia();
                if (media == null || media.getId() == currentMediaId) {
                    continue;
                }
                result.add(item);
                if (result.size() >= max) {
                    break;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Could not load the queue", e);
        }
        return result;
    }

    /** Row without click handling (clicks are set by the list template or by {@link #buildStaticRow}). */
    static RemoteViews buildRow(Context context, FeedItem item, UpNextWidget.Style style) {
        FeedMedia media = item.getMedia();
        RemoteViews row = new RemoteViews(context.getPackageName(), R.layout.upnext_widget_item);
        row.setTextColor(R.id.upnextItemTitle, style.titleColor());
        row.setImageViewResource(R.id.upnextItemPlay,
                style.buttonBackground ? R.drawable.upnext_ic_play : R.drawable.upnext_ic_play_outline);
        styleButton(context, row, R.id.upnextItemPlay, style, 10, 2);
        row.setTextViewText(R.id.upnextItemTitle, item.getTitle());
        row.setTextViewText(R.id.upnextItemDuration, getTimeText(context, media));
        int size = context.getResources().getDimensionPixelSize(R.dimen.upnext_item_cover);
        Bitmap cover = null;
        if (media != null) {
            synchronized (thumbnails) {
                cover = thumbnails.get(media.getId());
            }
            if (cover == null) {
                cover = loadCover(context, size, media);
                if (cover != null) {
                    synchronized (thumbnails) {
                        thumbnails.put(media.getId(), cover);
                    }
                }
            }
        }
        if (cover != null) {
            row.setImageViewBitmap(R.id.upnextItemCover, cover);
        } else {
            row.setImageViewResource(R.id.upnextItemCover, R.mipmap.ic_launcher);
        }
        return row;
    }

    private static RemoteViews buildStaticRow(Context context, FeedItem item, UpNextWidget.Style style) {
        RemoteViews row = buildRow(context, item, style);
        long mediaId = item.getMedia().getId();
        Intent play = createActionIntent(context, ACTION_PLAY);
        play.putExtra(EXTRA_MEDIA_ID, mediaId);
        // Unique data, so that the PendingIntents of different rows are not merged
        play.setData(Uri.parse("podjebcast-widget://play/" + mediaId));
        row.setOnClickPendingIntent(R.id.upnextItemPlay, PendingIntent.getActivity(context,
                R.id.pending_intent_upnext_play_item, play,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Intent openQueue = createActionIntent(context, ACTION_OPEN_QUEUE);
        row.setOnClickPendingIntent(R.id.upnextItem, PendingIntent.getActivity(context,
                R.id.pending_intent_upnext_open_queue, openQueue,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return row;
    }

    private static Intent createActionIntent(Context context, String action) {
        Intent intent = new Intent();
        intent.setClassName(context, ACTION_ACTIVITY);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        intent.putExtra(EXTRA_ACTION, action);
        return intent;
    }

    /** How many 72dp rows fit below the header (portrait height of the widget). */
    private static int getStaticRowCount(AppWidgetManager manager, int id) {
        int heightDp = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (heightDp <= 0) {
            heightDp = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180);
        }
        int available = heightDp - 24 - 112 - 4; // padding, header, gap
        return Math.max(1, available / 72);
    }

    private static PendingIntent createPlayTemplate(Context context) {
        Intent intent = new Intent();
        intent.setClassName(context, ACTION_ACTIVITY);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 31) {
            flags |= PendingIntent.FLAG_MUTABLE; // needed for the fill-in intents (action + media id)
        }
        return PendingIntent.getActivity(context, R.id.pending_intent_upnext_play_item, intent, flags);
    }

    /** "1h 35m left" for the current episode. */
    private static String getTimeLeftText(Context context, int position, int duration, float speed) {
        if (duration <= 0) {
            return "";
        }
        int left = new TimeSpeedConverter(speed).convert(Math.max(0, duration - Math.max(0, position)));
        return context.getString(R.string.upnext_widget_time_left, formatHoursMinutes(left));
    }

    /** Duration of a queued episode, or time left if it was already started. */
    static String getTimeText(Context context, FeedMedia media) {
        if (media == null || media.getDuration() <= 0) {
            return "";
        }
        if (media.getPosition() > 0) {
            int left = Math.max(0, media.getDuration() - media.getPosition());
            return context.getString(R.string.upnext_widget_time_left, formatHoursMinutes(left));
        }
        return formatHoursMinutes(media.getDuration());
    }

    private static String formatHoursMinutes(int millis) {
        long totalMinutes = Math.max(1, Math.round(millis / 60000.0));
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (hours == 0) {
            return minutes + "m";
        } else if (minutes == 0) {
            return hours + "h";
        }
        return hours + "h " + minutes + "m";
    }

    static Bitmap loadCover(Context context, int size, FeedMedia media) {
        int radius = context.getResources().getDimensionPixelSize(R.dimen.upnext_cover_radius);
        String[] locations = {media.getImageLocation(), ImageResourceUtils.getFallbackImageLocation(media)};
        for (String location : locations) {
            if (location == null) {
                continue;
            }
            try {
                return Glide.with(context)
                        .asBitmap()
                        .load(location)
                        .dontAnimate()
                        .transform(new CenterCrop(), new RoundedCorners(radius))
                        .submit(size, size)
                        .get(1000, TimeUnit.MILLISECONDS);
            } catch (Throwable t) {
                Log.d(TAG, "Cover not loaded: " + location);
            }
        }
        return null;
    }
}
