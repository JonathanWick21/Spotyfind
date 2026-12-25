package io.github.jonathanwick21.spotyfind.listening;

import io.github.jonathanwick21.spotyfind.spotify.SpotifyTrack;

public record SharedTrack(String trackId, String trackName, String artists) {

    public static SharedTrack from(SpotifyTrack track) {

        return new SharedTrack(track.id(), track.name(), track.artistsNames());

    }


    public static SharedTrack from(NowPlaying nowPlaying) {
        return new SharedTrack(nowPlaying.getTrackId(), nowPlaying.getTrackName(), nowPlaying.getArtists());
    }

}
