package io.github.jonathanwick21.spotyfind.location;

import io.github.jonathanwick21.spotyfind.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

import java.time.Instant;

@Entity
@Table(name = "user_location")
@Getter
@Setter
@NoArgsConstructor
public class UserLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, columnDefinition = "geography(Point, 4326)")
    private Point coordinates;

    @Column(name = "recorded_at")
    private Instant recordedAt;

    @Column(name = "received_at")
    private Instant receivedAt;
}
