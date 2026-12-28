package io.github.jonathanwick21.spotyfind.spotify;

import io.github.jonathanwick21.spotyfind.listening.SharedTrack;
import io.github.jonathanwick21.spotyfind.listening.TrackSharingService;
import io.github.jonathanwick21.spotyfind.user.User;
import io.github.jonathanwick21.spotyfind.user.UserService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
public class DebugController {

    private final UserService userService;
    private final TrackSharingService trackSharingService;

    public DebugController(UserService userService, TrackSharingService trackSharingService) {
        this.userService = userService;
        this.trackSharingService = trackSharingService;
    }

    @GetMapping("/api/debug/track-to-share")
    public ResponseEntity<SharedTrack> trackToShare(@AuthenticationPrincipal OAuth2User principal){
        User user = userService.getUser(principal.getName());
        return trackSharingService.getTrackToShare(user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}