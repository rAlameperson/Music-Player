package com.maxfour.music.views;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.maxfour.music.adapter.song.PlayingQueueAdapter;

/**
 * Adds empty space after the last song in the playing queue, so the song that is playing can
 * always scroll to the top of the list, even near the end of the queue.
 */
public class QueueEndSpacing extends RecyclerView.ItemDecoration {
    private final PlayingQueueAdapter adapter;
    private int rowHeight = 0;

    public QueueEndSpacing(@NonNull PlayingQueueAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        outRect.set(0, 0, 0, 0);
        final int count = state.getItemCount();
        if (count == 0 || parent.getChildAdapterPosition(view) != count - 1) return;

        // Remember the height of a normal row from rows already on screen.
        for (int i = 0; i < parent.getChildCount(); i++) {
            int h = parent.getChildAt(i).getHeight();
            if (h > 0) {
                rowHeight = h;
                break;
            }
        }
        if (rowHeight == 0) {
            rowHeight = (int) (72 * parent.getResources().getDisplayMetrics().density);
        }

        final int rowsFromCurrent = count - Math.max(0, adapter.getCurrent());
        final int listHeight = parent.getHeight() - parent.getPaddingTop() - parent.getPaddingBottom();
        outRect.bottom = Math.max(0, listHeight - rowsFromCurrent * rowHeight);
    }
}
