package io.github.jonathanwick21.spotyfind.listening;


import io.github.jonathanwick21.spotyfind.spotify.CurrentlyPlayingResponse;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyArtist;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyTrack;
import io.github.jonathanwick21.spotyfind.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ListeningService {

    private final NowPlayingRepository nowPlayingRepository;

    public ListeningService(NowPlayingRepository nowPlayingRepository) {
        this.nowPlayingRepository = nowPlayingRepository;
    }

    @Transactional
    public void updateNowPlaying(User user, CurrentlyPlayingResponse response) {

        Instant now = Instant.now();

        NowPlaying userNowPlaying = nowPlayingRepository
                .findByUserId(user.getId())
                .orElseGet(() -> {
                    NowPlaying newNowPlaying = new NowPlaying();
                    newNowPlaying.setUser(user);
                    return newNowPlaying;
                });

        SpotifyTrack item = response.item();
        userNowPlaying.setUpdatedAt(now);
        userNowPlaying.setTrackId(item.id());
        userNowPlaying.setTrackName(item.name());
        //Guarda todos los artistas de la lista en un solo string separado por comas
        userNowPlaying.setArtists(item.artists().stream()
                .map(SpotifyArtist::name)
                .collect(Collectors.joining(", ")));
        userNowPlaying.setPlaying(response.isPlaying());

        nowPlayingRepository.save(userNowPlaying);

    }

    //Cuando viene sin Track
    @Transactional
    public void markNotPlaying(User user) {

        nowPlayingRepository
                .findByUserId(user.getId())
                .ifPresent(nowPlaying -> {
                    nowPlaying.setPlaying(false);
                    nowPlaying.setUpdatedAt(Instant.now());
                    nowPlayingRepository.save(nowPlaying);
                });
    }

}
