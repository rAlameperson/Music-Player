package com.maxfour.music.views;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.maxfour.music.adapter.song.PlayingQueueAdapter;

/**
 * Layout manager for the playing queue that stops scrolling at the song that is playing,
 * so songs that already played (shown with negative numbers) can't be scrolled into view.
 * They stay in the queue, so "previous" still works.
 */
public class QueueLayoutManager extends LinearLayoutManager {
    private final PlayingQueueAdapter adapter;

    public QueueLayoutManager(Context context, @NonNull PlayingQueueAdapter adapter) {
        super(context);
        this.adapter = adapter;
    }

    @Override
    public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
        if (dy < 0) {
            final View limit = findViewByPosition(adapter.getCurrent());
            if (limit != null) {
                final int distanceToLimit = getDecoratedTop(limit) - getPaddingTop();
                if (distanceToLimit >= 0) {
                    return 0; // already at the playing song
                }
                dy = Math.max(dy, distanceToLimit); // stop exactly on it
            }
        }
        return super.scrollVerticallyBy(dy, recycler, state);
    }
}
