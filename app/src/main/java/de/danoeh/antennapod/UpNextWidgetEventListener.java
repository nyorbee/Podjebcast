package de.danoeh.antennapod;

import android.content.Context;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import de.danoeh.antennapod.event.FeedItemEvent;
import de.danoeh.antennapod.event.QueueEvent;
import de.danoeh.antennapod.ui.widget.UpNextWidget;

/**
 * Podjebcast: refreshes the "up next" widget when the queue changes (also while nothing is playing).
 */
public class UpNextWidgetEventListener {
    private final Context context;

    public UpNextWidgetEventListener(Context context) {
        this.context = context.getApplicationContext();
    }

    @Subscribe(threadMode = ThreadMode.BACKGROUND)
    public void onQueueEvent(QueueEvent event) {
        UpNextWidget.notifyQueueChanged(context);
    }

    @Subscribe(threadMode = ThreadMode.BACKGROUND)
    public void onFeedItemEvent(FeedItemEvent event) {
        // played state, position or title of a queued episode may have changed
        UpNextWidget.notifyQueueChanged(context);
    }
}
