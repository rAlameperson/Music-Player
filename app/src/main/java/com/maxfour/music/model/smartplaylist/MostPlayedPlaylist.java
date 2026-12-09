package com.maxfour.music.model.smartplaylist;

import android.content.Context;
import android.os.Parcel;

import androidx.annotation.NonNull;

import com.maxfour.music.R;
import com.maxfour.music.loader.TopAndRecentlyPlayedSongsLoader;
import com.maxfour.music.model.Song;
import com.maxfour.music.provider.PlayStatsStore;

import java.util.List;

public class MostPlayedPlaylist extends AbsSmartPlaylist {

    public MostPlayedPlaylist(@NonNull Context context) {
        super(context.getString(R.string.most_played), R.drawable.ic_music_note_white_24dp);
    }

    @NonNull
    @Override
    public List<Song> getSongs(@NonNull Context context) {
        return TopAndRecentlyPlayedSongsLoader.getMostPlayedSongs(context);
    }

    @Override
    public void clear(@NonNull Context context) {
        // Resets lifetime plays, skips and last-played dates (the app asks for confirmation first).
        PlayStatsStore.getInstance(context).clear();
    }


    @Override
    public int describeContents() {
        return 0;
    }

    protected MostPlayedPlaylist(Parcel in) {
        super(in);
    }

    public static final Creator<MostPlayedPlaylist> CREATOR = new Creator<MostPlayedPlaylist>() {
        public MostPlayedPlaylist createFromParcel(Parcel source) {
            return new MostPlayedPlaylist(source);
        }

        public MostPlayedPlaylist[] newArray(int size) {
            return new MostPlayedPlaylist[size];
        }
    };
}
