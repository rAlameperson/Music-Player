package com.maxfour.music.provider;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Lifetime play statistics per song: plays, skips and the time it was last played.
 * Unlike {@link SongPlayCountStore}, nothing here decays or expires.
 */
public class PlayStatsStore extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "play_stats.db";
    private static final int VERSION = 1;

    public static final String TABLE = "play_stats";
    public static final String ID = "song_id";
    public static final String PLAYS = "plays";
    public static final String SKIPS = "skips";
    public static final String LAST_PLAYED = "last_played";

    private static PlayStatsStore sInstance = null;

    // song id -> plays, loaded once so song lists can show counts without a database read per row
    private Map<Long, Long> playsCache = null;

    public static synchronized PlayStatsStore getInstance(@NonNull final Context context) {
        if (sInstance == null) {
            sInstance = new PlayStatsStore(context.getApplicationContext());
        }
        return sInstance;
    }

    private PlayStatsStore(final Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    @Override
    public void onCreate(@NonNull final SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE + " ("
                + ID + " INTEGER PRIMARY KEY, "
                + PLAYS + " INTEGER NOT NULL DEFAULT 0, "
                + SKIPS + " INTEGER NOT NULL DEFAULT 0, "
                + LAST_PLAYED + " INTEGER NOT NULL DEFAULT 0);");
    }

    @Override
    public void onUpgrade(@NonNull final SQLiteDatabase db, final int oldVersion, final int newVersion) {
        // Never drop this table: it holds lifetime history. Add columns with ALTER TABLE in future versions.
    }

    @Override
    public void onDowngrade(@NonNull final SQLiteDatabase db, final int oldVersion, final int newVersion) {
        // Keep the data.
    }

    private void ensureRow(SQLiteDatabase db, long songId) {
        db.execSQL("INSERT OR IGNORE INTO " + TABLE + " (" + ID + ") VALUES (?)", new Object[]{songId});
    }

    public synchronized void addPlay(final long songId) {
        if (songId < 0) return;
        final SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ensureRow(db, songId);
            db.execSQL("UPDATE " + TABLE + " SET " + PLAYS + " = " + PLAYS + " + 1, "
                            + LAST_PLAYED + " = ? WHERE " + ID + " = ?",
                    new Object[]{System.currentTimeMillis(), songId});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        if (playsCache != null) {
            Long old = playsCache.get(songId);
            playsCache.put(songId, (old == null ? 0 : old) + 1);
        }
    }

    /**
     * Lifetime plays for one song, from the in-memory cache.
     */
    public synchronized long getPlays(final long songId) {
        if (playsCache == null) {
            playsCache = new HashMap<>();
            try (Cursor c = getReadableDatabase().query(TABLE, new String[]{ID, PLAYS},
                    PLAYS + " > 0", null, null, null, null)) {
                while (c != null && c.moveToNext()) {
                    playsCache.put(c.getLong(0), c.getLong(1));
                }
            }
        }
        Long plays = playsCache.get(songId);
        return plays == null ? 0 : plays;
    }

    public synchronized void addSkip(final long songId) {
        if (songId < 0) return;
        final SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ensureRow(db, songId);
            db.execSQL("UPDATE " + TABLE + " SET " + SKIPS + " = " + SKIPS + " + 1 WHERE " + ID + " = ?",
                    new Object[]{songId});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * @return {plays, skips, lastPlayedMillis}; all zero if the song has no record.
     */
    @NonNull
    public long[] getStats(final long songId) {
        final long[] result = new long[]{0, 0, 0};
        try (Cursor c = getReadableDatabase().query(TABLE, new String[]{PLAYS, SKIPS, LAST_PLAYED},
                ID + " = ?", new String[]{String.valueOf(songId)}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                result[0] = c.getLong(0);
                result[1] = c.getLong(1);
                result[2] = c.getLong(2);
            }
        }
        return result;
    }

    /**
     * Song IDs ordered by lifetime plays (ties broken by most recently played).
     */
    public Cursor getMostPlayed(final int limit) {
        return getReadableDatabase().query(TABLE, new String[]{ID}, PLAYS + " > 0", null, null, null,
                PLAYS + " DESC, " + LAST_PLAYED + " DESC", limit <= 0 ? null : String.valueOf(limit));
    }

    public synchronized void removeItem(final long songId) {
        getWritableDatabase().delete(TABLE, ID + " = ?", new String[]{String.valueOf(songId)});
        if (playsCache != null) playsCache.remove(songId);
    }

    public synchronized void clear() {
        getWritableDatabase().delete(TABLE, null, null);
        playsCache = null;
    }
}
