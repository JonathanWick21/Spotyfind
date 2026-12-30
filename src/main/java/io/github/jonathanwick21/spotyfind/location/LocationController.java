package io.github.jonathanwick21.spotyfind.location;

import io.github.jonathanwick21.spotyfind.user.User;
import io.github.jonathanwick21.spotyfind.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocationController {

    private final UserService userService;
    private final LocationService locationService;

    public LocationController(UserService userService, LocationService locationService) {
        this.userService = userService;
        this.locationService = locationService;
    }

    @PostMapping("/api/location")
    public ResponseEntity<Void> updateLocation(
            @AuthenticationPrincipal OAuth2User principal,
            @Valid @RequestBody LocationRequest request) {
        User user = userService.getUser(principal.getName());
        locationService.updateLocation(user, request.latitude(), request.longitude(), request.recordedAt());

        return ResponseEntity.noContent().build();
    }
}
