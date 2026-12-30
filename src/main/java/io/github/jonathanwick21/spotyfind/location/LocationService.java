package io.github.jonathanwick21.spotyfind.location;

import io.github.jonathanwick21.spotyfind.user.User;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class LocationService {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    private final UserLocationRepository userLocationRepository;

    public LocationService(UserLocationRepository userLocationRepository) {
        this.userLocationRepository = userLocationRepository;
    }

    @Transactional
    public void updateLocation(User user, double latitude, double longitude, Instant recordedAt) {

        Point point = GEOMETRY_FACTORY.createPoint(new Coordinate(longitude, latitude));

        Instant now = Instant.now();

        UserLocation userLocation = userLocationRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserLocation newUserLocation = new UserLocation();
                    newUserLocation.setUser(user);

                    return newUserLocation;
                });

        userLocation.setCoordinates(point);
        userLocation.setRecordedAt(recordedAt);
        userLocation.setReceivedAt(now);

        userLocationRepository.save(userLocation);
    }


}
