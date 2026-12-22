package de.danoeh.antennapod.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import de.danoeh.antennapod.model.feed.FeedMedia;
import de.danoeh.antennapod.playback.service.PlaybackServiceStarter;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.appstartintent.MainActivityStarter;
import de.danoeh.antennapod.ui.screen.queue.QueueFragment;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * Podjebcast: invisible activity for taps in the "up next" widget.
 * Play button: starts that episode without opening the app. Rest of the row: opens the queue.
 */
public class WidgetActionActivity extends Activity {
    private static final String TAG = "WidgetActionActivity";
    /** Same values as in UpNextWidgetUpdater. */
    public static final String EXTRA_MEDIA_ID = "pl.nyorbee.podjebcast.EXTRA_MEDIA_ID";
    public static final String EXTRA_ACTION = "pl.nyorbee.podjebcast.EXTRA_WIDGET_ACTION";
    public static final String ACTION_PLAY = "play";
    public static final String ACTION_OPEN_QUEUE = "open_queue";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        String action = intent.getStringExtra(EXTRA_ACTION);
        long mediaId = intent.getLongExtra(EXTRA_MEDIA_ID, -1);
        if (ACTION_PLAY.equals(action) && mediaId >= 0) {
            play(mediaId);
        } else {
            openQueue();
            finish();
        }
    }

    private void openQueue() {
        Intent queue = new MainActivityStarter(this)
                .withFragmentLoaded(QueueFragment.TAG)
                .withClearBackStack()
                .getIntent();
        queue.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(queue);
    }

    private void play(long mediaId) {
        //noinspection ResultOfMethodCallIgnored
        Maybe.fromCallable(() -> DBReader.getFeedMedia(mediaId))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(media -> {
                    new PlaybackServiceStarter(getApplicationContext(), media).start();
                    finish();
                }, error -> {
                    Log.e(TAG, "Could not start episode " + mediaId, error);
                    openQueue();
                    finish();
                }, () -> {
                    openQueue();
                    finish();
                });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
