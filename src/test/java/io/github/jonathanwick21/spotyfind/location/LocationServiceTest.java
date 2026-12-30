package io.github.jonathanwick21.spotyfind.location;

import io.github.jonathanwick21.spotyfind.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LocationServiceTest {

    @Mock
    private UserLocationRepository userLocationRepository;

    @InjectMocks
    private LocationService locationService;

    private User user;
    private Instant oldDate = Instant.parse("2025-01-01T10:00:00Z");
    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setSpotifyId("spotify123");
    }

    @Test
    void updateLocation_createsRow_whenNoLocation() {
        //Given
        when(userLocationRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        //When
        locationService.updateLocation(user, 38.2669, -0.6983, oldDate);

        //Then
        ArgumentCaptor<UserLocation> captor = ArgumentCaptor.forClass(UserLocation.class);
        verify(userLocationRepository).save(captor.capture());
        UserLocation saved = captor.getValue();

        assertThat(saved.getUser()).isEqualTo(user);
        assertThat(saved.getCoordinates().getX()).isEqualTo(-0.6983);
        assertThat(saved.getCoordinates().getY()).isEqualTo(38.2669);
        assertThat(saved.getRecordedAt()).isEqualTo(oldDate);
        assertThat(saved.getReceivedAt()).isNotNull();
        assertThat(saved.getCoordinates().getSRID()).isEqualTo(4326);
    }

    @Test
    void updateLocation_updatesRow_whenLocationHasRow() {
        //Given
        UserLocation existing = new UserLocation();
        existing.setId(1L);
        existing.setUser(user);
        existing.setRecordedAt(oldDate);
        existing.setReceivedAt(oldDate);
        existing.setCoordinates(GEOMETRY_FACTORY.createPoint(new Coordinate(-3.7038, 40.4168)));

        Instant newDate = Instant.parse("2025-06-01T12:00:00Z");

        when(userLocationRepository.findByUserId(1L))
                .thenReturn(Optional.of(existing));

        //When
        locationService.updateLocation(user, 38.2669, -0.6983, newDate);

        //Then
        assertThat(existing.getUser()).isEqualTo(user);
        assertThat(existing.getCoordinates().getX()).isEqualTo(-0.6983);
        assertThat(existing.getCoordinates().getY()).isEqualTo(38.2669);
        assertThat(existing.getRecordedAt()).isEqualTo(newDate);
        assertThat(existing.getReceivedAt()).isAfter(oldDate);
        assertThat(existing.getCoordinates().getSRID()).isEqualTo(4326);

        verify(userLocationRepository).save(existing);

    }

}
