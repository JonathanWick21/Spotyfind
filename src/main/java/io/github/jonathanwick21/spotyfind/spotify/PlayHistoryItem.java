package io.github.jonathanwick21.spotyfind.spotify;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record PlayHistoryItem(
        SpotifyTrack track,
        @JsonProperty("played_at")Instant playedAt
        ) {
}
