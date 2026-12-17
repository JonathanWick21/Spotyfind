package io.github.jonathanwick21.spotyfind.user;


import io.github.jonathanwick21.spotyfind.spotify.CurrentlyPlayingResponse;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class UserController {

    private final UserService userService;
    private final SpotifyClient spotifyClient;

    public UserController(UserService userService, SpotifyClient spotifyClient) {
        this.userService = userService;
        this.spotifyClient = spotifyClient;
    }

    @GetMapping("/api/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal OAuth2User user) {
        return ResponseEntity.ok(userService.getUserBySpotifyId(user.getName()));
    }

}
