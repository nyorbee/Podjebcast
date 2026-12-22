package de.danoeh.antennapod.ui.preferences.screen.about;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import de.danoeh.antennapod.ui.common.IntentUtils;
import de.danoeh.antennapod.ui.preferences.R;

/**
 * "Created by IT Guy" banner: the left half opens Facebook, the right half opens GitHub.
 */
public class CreatedBannerPreference extends Preference {
    private static final String URL_FACEBOOK = "https://www.facebook.com/ajtiguy";
    private static final String URL_GITHUB = "https://github.com/nyorbee";

    public CreatedBannerPreference(@NonNull Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.about_created_banner);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        holder.itemView.setClickable(false);
        holder.findViewById(R.id.createdBannerLeft).setOnClickListener(
                v -> IntentUtils.openInBrowser(getContext(), URL_FACEBOOK));
        holder.findViewById(R.id.createdBannerRight).setOnClickListener(
                v -> IntentUtils.openInBrowser(getContext(), URL_GITHUB));
    }
}
