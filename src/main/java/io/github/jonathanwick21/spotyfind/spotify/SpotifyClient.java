package io.github.jonathanwick21.spotyfind.spotify;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class SpotifyClient {

    private static final String CLIENT_REGISTRATION_ID = "spotify";

    private final RestClient spotifyRestClient;
    private final OAuth2AuthorizedClientManager authorizedClientManager;

    public SpotifyClient(RestClient spotifyRestClient, OAuth2AuthorizedClientManager authorizedClientManager) {
        this.spotifyRestClient = spotifyRestClient;
        this.authorizedClientManager = authorizedClientManager;
    }

    public Optional<CurrentlyPlayingResponse> getCurrentlyPlaying(String spotifyId){

        String accessToken = getAccessToken(spotifyId);

        ResponseEntity<CurrentlyPlayingResponse> response = spotifyRestClient.get()
                .uri("/me/player/currently-playing")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .toEntity(CurrentlyPlayingResponse.class);

        if (response.getStatusCode().isSameCodeAs(HttpStatus.NO_CONTENT)){
            return Optional.empty();
        }

        CurrentlyPlayingResponse body = response.getBody();
        if (body == null || body.item() == null || !"track".equals(body.currentlyPlayingType())){
            return Optional.empty();
        }

        return Optional.of(body);

    }

    public Optional<SpotifyTrack> getLastPlayedTrack(String spotifyId) {
        String accessToken = getAccessToken(spotifyId);

        RecentlyPlayedResponse body = spotifyRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/me/player/recently-played")
                        .queryParam("limit", 1)
                        .build())
                .headers(httpHeaders -> httpHeaders.setBearerAuth(accessToken))
                .retrieve()
                .body(RecentlyPlayedResponse.class);

        if (body == null || body.items() == null){
            return Optional.empty();
        }

        return body.items().stream()
                .findFirst()
                .map(PlayHistoryItem::track);
    }


    private String getAccessToken(String spotifyId) {
        OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest
                .withClientRegistrationId(CLIENT_REGISTRATION_ID)
                .principal(spotifyId)
                .build();

        OAuth2AuthorizedClient authorizedClient = authorizedClientManager.authorize(request);

        if (authorizedClient == null) {
            throw new IllegalStateException("No hay tokens en Spotify para el usuario " + spotifyId);
        }
        return authorizedClient.getAccessToken().getTokenValue();
    }
}
