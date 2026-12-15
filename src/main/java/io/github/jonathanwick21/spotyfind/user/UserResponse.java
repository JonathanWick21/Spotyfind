package io.github.jonathanwick21.spotyfind.user;

import java.time.Instant;

public record UserResponse(
        String spotifyId,
        String displayName,
        Instant createdAt
) {
    public static UserResponse from(User user){
        return new UserResponse(
                user.getSpotifyId(),
                user.getDisplayName(),
                user.getCreatedAt()
        );
    }
}
