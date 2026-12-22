package io.github.jonathanwick21.spotyfind.listening;

import io.github.jonathanwick21.spotyfind.spotify.CurrentlyPlayingResponse;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyArtist;
import io.github.jonathanwick21.spotyfind.spotify.SpotifyTrack;
import io.github.jonathanwick21.spotyfind.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ListeningServiceTest {

    @Mock
    private NowPlayingRepository nowPlayingRepository;

    @InjectMocks
    private ListeningService listeningService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setSpotifyId("spotify123");
    }

    @Test
    void updateNowPlaying_createsRow_whenUserHasNone() {
        //Given
        when(nowPlayingRepository.findByUserId(1L)).thenReturn(Optional.empty());

        CurrentlyPlayingResponse response = new CurrentlyPlayingResponse(
                true,
                "track",
                new SpotifyTrack("track1", "Under Pressure", List.of(
                        new SpotifyArtist("Queen"),
                        new SpotifyArtist("David Bowie")
                ))
        );

        //When
        listeningService.updateNowPlaying(user, response);

        //Then
        ArgumentCaptor<NowPlaying> captor = ArgumentCaptor.forClass(NowPlaying.class);
        verify(nowPlayingRepository).save(captor.capture());
        NowPlaying saved = captor.getValue();

        assertThat(saved.getUser()).isEqualTo(user);
        assertThat(saved.getTrackId()).isEqualTo("track1");
        assertThat(saved.getTrackName()).isEqualTo("Under Pressure");
        assertThat(saved.getArtists()).isEqualTo("Queen, David Bowie");
        assertThat(saved.isPlaying()).isTrue();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void updateNowPlaying_updatesRow_whenUserHasRow() {
        //Given

        NowPlaying existing = new NowPlaying();
        existing.setPlaying(true);
        existing.setUser(user);
        existing.setId(1L);
        Instant oldDate = Instant.parse("2025-01-01T10:00:00Z");
        existing.setUpdatedAt(oldDate);
        existing.setTrackName("In Bloom");
        existing.setArtists("Nirvana");
        existing.setTrackId("track1");


        CurrentlyPlayingResponse response = new CurrentlyPlayingResponse(
                true,
                "track",
                new SpotifyTrack("track2", "Under Pressure", List.of(
                        new SpotifyArtist("Queen"),
                        new SpotifyArtist("David Bowie")
                ))
        );

        when(nowPlayingRepository.findByUserId(1L)).thenReturn(Optional.of(existing));

        //When
        listeningService.updateNowPlaying(user, response);

        //Then
        assertThat(existing.getTrackId()).isEqualTo("track2");
        assertThat(existing.getTrackName()).isEqualTo("Under Pressure");
        assertThat(existing.getArtists()).isEqualTo("Queen, David Bowie");
        assertThat(existing.isPlaying()).isTrue();
        assertThat(existing.getUpdatedAt()).isAfter(oldDate);

        assertThat(existing.getId()).isEqualTo(1L);
        assertThat(existing.getUser()).isEqualTo(user);

        verify(nowPlayingRepository).save(existing);


    }

    @Test
    void markNotPlaying_keepTrack_whenUserHasRow() {

        //Given
        NowPlaying existing = new NowPlaying();
        existing.setPlaying(true);
        existing.setUser(user);
        existing.setId(1L);
        Instant oldDate = Instant.parse("2025-01-01T10:00:00Z");
        existing.setUpdatedAt(oldDate);
        existing.setTrackName("In Bloom");
        existing.setArtists("Nirvana");
        existing.setTrackId("track1");

        when(nowPlayingRepository.findByUserId(1L)).thenReturn(Optional.of(existing));

        //When
        listeningService.markNotPlaying(user);

        //Then
        assertThat(existing.isPlaying()).isFalse();
        assertThat(existing.getUser()).isEqualTo(user);
        assertThat(existing.getTrackId()).isEqualTo("track1");
        assertThat(existing.getTrackName()).isEqualTo("In Bloom");
        assertThat(existing.getArtists()).isEqualTo("Nirvana");
        assertThat(existing.getUpdatedAt()).isAfter(oldDate);

        verify(nowPlayingRepository).save(existing);
    }

    @Test
    void markNotPlaying_doesNothing_whenUserHasNoRow() {

        //Given
        when(nowPlayingRepository.findByUserId(1L)).thenReturn(Optional.empty());

        //When
        listeningService.markNotPlaying(user);

        //Then
        verify(nowPlayingRepository, never()).save(any());

    }

}
