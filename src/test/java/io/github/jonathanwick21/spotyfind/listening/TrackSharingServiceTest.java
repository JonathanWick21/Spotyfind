package io.github.jonathanwick21.spotyfind.listening;

import io.github.jonathanwick21.spotyfind.spotify.CurrentlyPlayingResponse;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyArtist;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyClient;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyTrack;
import io.github.jonathanwick21.spotyfind.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class TrackSharingServiceTest {

    @Mock
    private SpotifyClient spotifyClient;

    @Mock
    private ListeningService listeningService;

    @InjectMocks
    private TrackSharingService trackSharingService;

    private User user;
    private SpotifyTrack spotifyTrack;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setSpotifyId("spotify123");

        spotifyTrack = new SpotifyTrack("track1", "Paranoid",
                List.of(new SpotifyArtist("Black Sabbath")));
    }

    @Test
    void getTrackToShare_returnsCurrentTrack_whenSomethingIsPlaying() {
        //Given
        when(spotifyClient.getCurrentlyPlaying("spotify123"))
                .thenReturn(Optional.of(new CurrentlyPlayingResponse(true, "track", spotifyTrack)));

        //When
        Optional<SharedTrack> result = trackSharingService.getTrackToShare(user);

        //Then
        assertThat(result).contains(new SharedTrack("track1", "Paranoid", "Black Sabbath"));

        verify(listeningService).updateNowPlaying(user, spotifyTrack, true);

        verify(spotifyClient, never()).getLastPlayedTrack(any());
    }

    @Test
    void getTrackToShare_returnsLastPlayed_whenNothingIsPlaying() {
        //Given
        when(spotifyClient.getCurrentlyPlaying("spotify123"))
                .thenReturn(Optional.empty());
        when(spotifyClient.getLastPlayedTrack("spotify123"))
                .thenReturn(Optional.of(spotifyTrack));

        //When
        Optional<SharedTrack> result = trackSharingService.getTrackToShare(user);

        //Then
        assertThat(result).contains(new SharedTrack("track1", "Paranoid", "Black Sabbath"));

        verify(listeningService).updateNowPlaying(user, spotifyTrack, false);

    }

    @Test
    void getTrackToShare_returnsStoredTrack_whenSpotifyHasNothing() {
        //Given
        SharedTrack stored = new SharedTrack(
                "track2",
                "In Bloom",
                "Nirvana"
        );
        when(spotifyClient.getCurrentlyPlaying("spotify123")).thenReturn(Optional.empty());
        when(spotifyClient.getLastPlayedTrack("spotify123")).thenReturn(Optional.empty());
        when(listeningService.getLastStoredTrack(user))
                .thenReturn(Optional.of(stored));

        //When
        Optional<SharedTrack> result = trackSharingService.getTrackToShare(user);

        //Then
        assertThat(result).contains(stored);

        verify(listeningService).markNotPlaying(user);
    }

    @Test
    void getTrackToShare_returnsEmpty_whenNothingStoredAnywhere() {
        //Given
        when(spotifyClient.getCurrentlyPlaying("spotify123"))
                .thenReturn(Optional.empty());
        when(spotifyClient.getLastPlayedTrack("spotify123"))
                .thenReturn(Optional.empty());
        when(listeningService.getLastStoredTrack(user))
                .thenReturn(Optional.empty());

        //When
        Optional<SharedTrack> result = trackSharingService.getTrackToShare(user);

        //Then
        assertThat(result).isEmpty();
    }

    @Test
    void getTrackToShare_returnsStoredTrack_whenSpotifyFails() {
        //Given
        SharedTrack stored = new SharedTrack(
                "track2",
                "In Bloom",
                "Nirvana"
        );
        when(spotifyClient.getCurrentlyPlaying("spotify123"))
                .thenThrow(new RuntimeException("Spotify caído"));
        when(listeningService.getLastStoredTrack(user))
                .thenReturn(Optional.of(stored));

        //When
        Optional<SharedTrack> result = trackSharingService.getTrackToShare(user);

        //Then
        assertThat(result).contains(stored);

        verify(listeningService, never()).updateNowPlaying(any(), any(), anyBoolean());
        verify(listeningService, never()).markNotPlaying(any());
    }

}
