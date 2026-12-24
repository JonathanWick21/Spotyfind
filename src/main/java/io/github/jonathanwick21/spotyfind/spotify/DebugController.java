package io.github.jonathanwick21.spotyfind.spotify;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DebugController {

    private final SpotifyClient spotifyClient;

    public DebugController(SpotifyClient spotifyClient) {
        this.spotifyClient = spotifyClient;
    }

    @GetMapping("/api/debug/now-playing")
    public ResponseEntity<CurrentlyPlayingResponse> nowPlaying(@AuthenticationPrincipal OAuth2User user) {
        return spotifyClient.getCurrentlyPlaying(user.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/api/debug/last-played")
    public ResponseEntity<SpotifyTrack> lastPlayed(@AuthenticationPrincipal OAuth2User user) {
        return spotifyClient.getLastPlayedTrack(user.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}