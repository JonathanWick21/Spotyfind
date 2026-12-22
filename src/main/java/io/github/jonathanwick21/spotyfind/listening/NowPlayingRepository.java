package io.github.jonathanwick21.spotyfind.listening;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

public interface NowPlayingRepository extends JpaRepository<NowPlaying, Long> {

    Optional<NowPlaying> findByUserId(Long userId);

}
