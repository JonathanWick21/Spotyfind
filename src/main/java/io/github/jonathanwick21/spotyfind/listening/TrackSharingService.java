package io.github.jonathanwick21.spotyfind.listening;

import io.github.jonathanwick21.spotyfind.spotify.CurrentlyPlayingResponse;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyClient;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyTrack;
import io.github.jonathanwick21.spotyfind.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class TrackSharingService {

    private static final Logger log = LoggerFactory.getLogger(TrackSharingService.class);

    private final SpotifyClient spotifyClient;
    private final ListeningService listeningService;

    public TrackSharingService(SpotifyClient spotifyClient, ListeningService listeningService) {
        this.spotifyClient = spotifyClient;
        this.listeningService = listeningService;
    }

    public Optional<SharedTrack> getTrackToShare(User user) {
        try {
            Optional<CurrentlyPlayingResponse> currentlyPlaying =
                    spotifyClient.getCurrentlyPlaying(user.getSpotifyId());

            //Caso cuando suena algo
            if (currentlyPlaying.isPresent()) {
                CurrentlyPlayingResponse current = currentlyPlaying.get();
                listeningService.updateNowPlaying(user, current.item(), current.isPlaying());
                return Optional.of(SharedTrack.from(current.item()));
            }

            //Caso si no hay nada sonando
            Optional<SpotifyTrack> track = spotifyClient.getLastPlayedTrack(user.getSpotifyId());
            if (track.isPresent()) {
                listeningService.updateNowPlaying(user, track.get(), false);
                return Optional.of(SharedTrack.from(track.get()));
            }

            //Caso Spotify no tiene nada
            listeningService.markNotPlaying(user);


        } catch (Exception e) {
            log.warn("No se pudo consultar Spotify para el usuario {}: {}",
                    user.getSpotifyId(), e.getMessage());
        }

        //Devolvemos lo ultimo que haya guardado para los de no tener nada y error (catch)
        return listeningService.getLastStoredTrack(user);
    }
}
