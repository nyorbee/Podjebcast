package de.danoeh.antennapod.ui.screen.queue;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.ui.common.ThemeUtils;

/**
 * Podjebcast: shows the current episode on top of the queue as "Now playing" (on a card),
 * and the rest of the queue under an "Up next" header, like Pocket Casts.
 */
public class QueueSectionDecoration extends RecyclerView.ItemDecoration {
    private final QueueRecyclerAdapter adapter;
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String nowPlaying;
    private final String upNext;
    private final int headerHeight;
    private final float padding;
    private final float cardMargin;
    private final float cardRadius;
    private final RectF cardRect = new RectF();

    public QueueSectionDecoration(Context context, QueueRecyclerAdapter adapter) {
        this.adapter = adapter;
        float density = context.getResources().getDisplayMetrics().density;
        headerHeight = (int) (36 * density);
        padding = 16 * density;
        cardMargin = 4 * density;
        cardRadius = 12 * density;
        nowPlaying = context.getString(R.string.queue_now_playing_header).toUpperCase(Locale.getDefault());
        upNext = context.getString(R.string.queue_up_next_header).toUpperCase(Locale.getDefault());
        textPaint.setColor(ThemeUtils.getColorFromAttr(context, R.attr.colorPrimary));
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setLetterSpacing(0.05f);
        textPaint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 13,
                context.getResources().getDisplayMetrics()));
        cardPaint.setColor(ThemeUtils.getColorFromAttr(context, R.attr.colorSurfaceContainerHigh));
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent,
                               @NonNull RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view);
        if (position == 0 || position == 1) {
            if (adapter.hasCurrentOnTop()) {
                outRect.top = headerHeight;
            }
        }
    }

    @Override
    public void onDraw(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        if (!adapter.hasCurrentOnTop()) {
            return;
        }
        boolean rtl = parent.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        textPaint.setTextAlign(rtl ? Paint.Align.RIGHT : Paint.Align.LEFT);
        float textX = rtl ? parent.getWidth() - padding : padding;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            int position = parent.getChildAdapterPosition(child);
            if (position != 0 && position != 1) {
                continue;
            }
            float top = child.getTop() + child.getTranslationY();
            if (position == 0) {
                cardRect.set(child.getLeft() + cardMargin, top + cardMargin / 2, child.getRight() - cardMargin,
                        child.getBottom() + child.getTranslationY() - cardMargin / 2);
                c.drawRoundRect(cardRect, cardRadius, cardRadius, cardPaint);
            }
            float baseline = top - headerHeight / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
            c.drawText(position == 0 ? nowPlaying : upNext, textX, baseline, textPaint);
        }
    }
}
