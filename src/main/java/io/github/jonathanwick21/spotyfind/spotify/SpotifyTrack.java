package io.github.jonathanwick21.spotyfind.spotify;

import java.util.List;

public record SpotifyTrack(
        String id,
        String name,
        List<SpotifyArtist> artists
) {
}
