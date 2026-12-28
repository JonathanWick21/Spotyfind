package io.github.jonathanwick21.spotyfind.spotify;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CurrentlyPlayingResponse(
        @JsonProperty("is_playing") boolean isPlaying,
        @JsonProperty("currently_playing_type") String currentlyPlayingType,
        SpotifyTrack item
) {
}
