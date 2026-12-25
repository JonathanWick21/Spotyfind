package io.github.jonathanwick21.spotyfind.user;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User registerOrUpdateUser(String spotifyId, String displayName) {
        Instant now = Instant.now();

        User user = userRepository.findBySpotifyId(spotifyId).orElseGet(() -> {
            User newUser = new User();
            newUser.setCreatedAt(now);
            newUser.setSpotifyId(spotifyId);
            return newUser;
        });
        user.setLastLoginAt(now);
        user.setDisplayName(displayName);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserBySpotifyId(String spotifyId){

        return UserResponse.from(getUser(spotifyId));
    }

    //Temporal, para pruebas
    @Transactional(readOnly = true)
    public User getUser(String spotifyId){

        return userRepository.findBySpotifyId(spotifyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    }

}
