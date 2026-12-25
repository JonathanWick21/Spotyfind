package io.github.jonathanwick21.spotyfind.spotify;

import java.util.List;
import java.util.stream.Collectors;

public record SpotifyTrack(
        String id,
        String name,
        List<SpotifyArtist> artists
) {

    public String artistsNames() {
        return artists.stream()
                .map(SpotifyArtist::name)
                .collect(Collectors.joining(", "));
    }

}
