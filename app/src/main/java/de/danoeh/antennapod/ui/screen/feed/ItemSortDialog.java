package de.danoeh.antennapod.ui.screen.feed;

import android.app.Dialog;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.databinding.SortDialogBinding;
import de.danoeh.antennapod.databinding.SortDialogItemActiveBinding;
import de.danoeh.antennapod.databinding.SortDialogItemBinding;
import de.danoeh.antennapod.model.feed.SortOrder;

public class ItemSortDialog extends BottomSheetDialogFragment {
    protected SortOrder sortOrder;
    protected SortDialogBinding viewBinding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        viewBinding = SortDialogBinding.inflate(inflater);
        populateList();
        viewBinding.keepSortedCheckbox.setOnCheckedChangeListener(
                (buttonView, isChecked) -> ItemSortDialog.this.onSelectionChanged());
        return viewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        viewBinding = null;
    }

    protected void populateList() {
        viewBinding.gridLayout.removeAllViews();
        onAddItem(R.string.episode_title, SortOrder.EPISODE_TITLE_A_Z, SortOrder.EPISODE_TITLE_Z_A, true);
        onAddItem(R.string.feed_title, SortOrder.FEED_TITLE_A_Z, SortOrder.FEED_TITLE_Z_A, true);
        onAddItem(R.string.duration, SortOrder.DURATION_SHORT_LONG, SortOrder.DURATION_LONG_SHORT, true);
        onAddItem(R.string.date, SortOrder.DATE_OLD_NEW, SortOrder.DATE_NEW_OLD, false);
        onAddItem(R.string.size, SortOrder.SIZE_SMALL_LARGE, SortOrder.SIZE_LARGE_SMALL, false);
        onAddItem(R.string.filename, SortOrder.EPISODE_FILENAME_A_Z, SortOrder.EPISODE_FILENAME_Z_A, true);
        onAddItem(R.string.random, SortOrder.RANDOM, SortOrder.RANDOM, true);
        onAddItem(R.string.smart_shuffle, SortOrder.SMART_SHUFFLE_OLD_NEW, SortOrder.SMART_SHUFFLE_NEW_OLD, false);
    }

    protected void onAddItem(int title, SortOrder ascending, SortOrder descending, boolean ascendingIsDefault) {
        if (sortOrder == ascending || sortOrder == descending) {
            SortDialogItemActiveBinding item = SortDialogItemActiveBinding.inflate(
                    getLayoutInflater(), viewBinding.gridLayout, false);
            item.button.setText(title);
            int hint = getDirectionHint(sortOrder);
            if (hint != 0) {
                // Podjebcast: say in words what the arrow means
                String titleText = getString(title);
                SpannableString text = new SpannableString(titleText + "\n" + getString(hint));
                text.setSpan(new RelativeSizeSpan(0.8f), titleText.length() + 1, text.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                item.button.setSingleLine(false);
                item.button.setMaxLines(2);
                item.button.setText(text);
            }
            SortOrder other;
            if (ascending == descending) {
                other = ascending;
            } else if (sortOrder == ascending) {
                item.button.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_full_up, 0);
                item.button.setContentDescription(getString(R.string.sort_ascending_description, getString(title)));
                other = descending;
            } else {
                item.button.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_full_down, 0);
                item.button.setContentDescription(getString(R.string.sort_descending_description, getString(title)));
                other = ascending;
            }
            item.button.setOnClickListener(v -> {
                sortOrder = other;
                populateList();
                onSelectionChanged();
            });
            viewBinding.gridLayout.addView(item.getRoot());
        } else {
            SortDialogItemBinding item = SortDialogItemBinding.inflate(
                    getLayoutInflater(), viewBinding.gridLayout, false);
            item.button.setText(title);
            item.button.setOnClickListener(v -> {
                sortOrder = ascendingIsDefault ? ascending : descending;
                populateList();
                onSelectionChanged();
            });
            viewBinding.gridLayout.addView(item.getRoot());
        }
    }

    protected void onSelectionChanged() {
    }

    private static int getDirectionHint(SortOrder order) {
        switch (order) {
            case DATE_NEW_OLD:
                return R.string.sort_hint_newest_first;
            case DATE_OLD_NEW:
                return R.string.sort_hint_oldest_first;
            case EPISODE_TITLE_A_Z:
            case FEED_TITLE_A_Z:
            case EPISODE_FILENAME_A_Z:
                return R.string.sort_hint_a_z;
            case EPISODE_TITLE_Z_A:
            case FEED_TITLE_Z_A:
            case EPISODE_FILENAME_Z_A:
                return R.string.sort_hint_z_a;
            case DURATION_SHORT_LONG:
                return R.string.sort_hint_shortest_first;
            case DURATION_LONG_SHORT:
                return R.string.sort_hint_longest_first;
            case SIZE_SMALL_LARGE:
                return R.string.sort_hint_smallest_first;
            case SIZE_LARGE_SMALL:
                return R.string.sort_hint_largest_first;
            case SMART_SHUFFLE_OLD_NEW:
                return R.string.sort_hint_older_first;
            case SMART_SHUFFLE_NEW_OLD:
                return R.string.sort_hint_newer_first;
            default:
                return 0;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) dialogInterface;
            setupFullHeight(bottomSheetDialog);
        });
        return dialog;
    }

    private void setupFullHeight(BottomSheetDialog bottomSheetDialog) {
        FrameLayout bottomSheet = bottomSheetDialog.findViewById(R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
            ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
            bottomSheet.setLayoutParams(layoutParams);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }
}
