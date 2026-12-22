package de.danoeh.antennapod.ui.screen.feed;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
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
        viewBinding.directionContainer.removeAllViews();
        viewBinding.directionContainer.setVisibility(View.GONE);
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
            if (ascending != descending) {
                // Podjebcast: the direction is chosen with two labelled buttons instead of an arrow
                showDirectionToggle(ascending, descending, ascendingIsDefault);
            }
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

    private void showDirectionToggle(SortOrder ascending, SortOrder descending, boolean ascendingIsDefault) {
        SortOrder first = ascendingIsDefault ? ascending : descending;
        SortOrder second = ascendingIsDefault ? descending : ascending;
        MaterialButtonToggleGroup group = new MaterialButtonToggleGroup(requireContext());
        group.setSingleSelection(true);
        group.setSelectionRequired(true);
        for (SortOrder order : new SortOrder[]{first, second}) {
            MaterialButton button = new MaterialButton(requireContext(), null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            button.setId(View.generateViewId());
            button.setText(getDirectionLabel(order));
            button.setTag(order);
            group.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (order == sortOrder) {
                group.check(button.getId());
            }
        }
        group.addOnButtonCheckedListener((toggleGroup, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            SortOrder chosen = (SortOrder) toggleGroup.findViewById(checkedId).getTag();
            if (chosen != sortOrder) {
                sortOrder = chosen;
                populateList();
                onSelectionChanged();
            }
        });
        viewBinding.directionContainer.addView(group, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        viewBinding.directionContainer.setVisibility(View.VISIBLE);
    }

    private static int getDirectionLabel(SortOrder order) {
        switch (order) {
            case DATE_NEW_OLD:
                return R.string.sort_dir_newest;
            case DATE_OLD_NEW:
                return R.string.sort_dir_oldest;
            case EPISODE_TITLE_A_Z:
            case FEED_TITLE_A_Z:
            case EPISODE_FILENAME_A_Z:
                return R.string.sort_dir_a_z;
            case EPISODE_TITLE_Z_A:
            case FEED_TITLE_Z_A:
            case EPISODE_FILENAME_Z_A:
                return R.string.sort_dir_z_a;
            case DURATION_SHORT_LONG:
                return R.string.sort_dir_shortest;
            case DURATION_LONG_SHORT:
                return R.string.sort_dir_longest;
            case SIZE_SMALL_LARGE:
                return R.string.sort_dir_smallest;
            case SIZE_LARGE_SMALL:
                return R.string.sort_dir_largest;
            case SMART_SHUFFLE_OLD_NEW:
                return R.string.sort_dir_older;
            case SMART_SHUFFLE_NEW_OLD:
                return R.string.sort_dir_newer;
            default:
                return R.string.sort;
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
