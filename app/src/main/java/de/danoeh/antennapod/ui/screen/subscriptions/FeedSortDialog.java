package de.danoeh.antennapod.ui.screen.subscriptions;

import android.content.Context;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import de.danoeh.antennapod.model.feed.FeedOrder;
import org.greenrobot.eventbus.EventBus;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.event.FeedItemEvent;
import de.danoeh.antennapod.storage.preferences.UserPreferences;

public class FeedSortDialog {
    public static void showDialog(Context context) {
        showDialog(context, null);
    }

    /**
     * @param onManualOrder called when "manual order" is chosen, to let the user arrange the podcasts
     */
    public static void showDialog(Context context, Runnable onManualOrder) {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(context);
        dialog.setTitle(context.getString(R.string.sort));
        dialog.setNegativeButton(android.R.string.cancel, (d, listener) -> d.dismiss());

        int selected = UserPreferences.getFeedOrder().id;
        List<String> entryValues =
                Arrays.asList(context.getResources().getStringArray(R.array.nav_drawer_feed_order_values));
        final int selectedIndex = entryValues.indexOf("" + selected);

        String[] items = context.getResources().getStringArray(R.array.nav_drawer_feed_order_options);
        dialog.setSingleChoiceItems(items, selectedIndex, (d, which) -> {
            FeedOrder chosen = FeedOrder.fromOrdinal(Integer.parseInt(entryValues.get(which)));
            if (selectedIndex != which) {
                UserPreferences.setFeedOrder(chosen);
                //Update subscriptions
                EventBus.getDefault().post(new FeedItemEvent(Collections.emptyList(), true));
            }
            d.dismiss();
            if (chosen == FeedOrder.MANUAL && onManualOrder != null) {
                // Choosing "manual order" (again) starts arranging the subscriptions
                onManualOrder.run();
            }
        });
        dialog.show();
    }
}
