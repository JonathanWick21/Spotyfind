package io.github.jonathanwick21.spotyfind.listening;

import io.github.jonathanwick21.spotyfind.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "now_playing")
@Getter
@Setter
@NoArgsConstructor
public class NowPlaying {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(name = "track_id")
    private String trackId;

    @Column(name = "track_name")
    private String trackName;

    @Column
    private String artists;

    @Column(name = "is_playing")
    private boolean isPlaying;

    @Column(name = "updated_at")
    private Instant updatedAt;

}
