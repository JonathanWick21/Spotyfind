package io.github.jonathanwick21.spotyfind.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void registerOrUpdateUser_createUser_whenNotExists() {

        //GIVEN (preparar)
        //El repositorio no encuentra el usuario
        when(userRepository.findBySpotifyId("spotify123")).thenReturn(Optional.empty());
        //Cuando guardes, devuelve el usuario que te pasan
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //WHEN (ejecutar)
        User result = userService.registerOrUpdateUser("spotify123", "Jonathan");

        // THEN (comprobar)
        assertThat(result.getSpotifyId()).isEqualTo("spotify123");
        assertThat(result.getDisplayName()).isEqualTo("Jonathan");
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getLastLoginAt()).isEqualTo(result.getCreatedAt());

        verify(userRepository).save(result);
    }

    @Test
    void registerOrUpdateUser_updateUser_whenExists() {
        //GIVEN
        Instant oldDate = Instant.parse("2025-01-01T10:00:00Z");
        User existing = new User();
        existing.setSpotifyId("spotify123");
        existing.setDisplayName("Old name");
        existing.setCreatedAt(oldDate);
        existing.setLastLoginAt(oldDate);

        when(userRepository.findBySpotifyId("spotify123")).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        //WHEN
        User result = userService.registerOrUpdateUser("spotify123", "New Name");

        //THEN
        assertThat(result.getCreatedAt()).isEqualTo(oldDate);
        assertThat(result.getDisplayName()).isEqualTo("New Name");
        assertThat(result.getLastLoginAt()).isAfter(oldDate);

        verify(userRepository).save(existing);
    }

    @Test
    void getUserBySpotifyId_throwsNotFound_whenNotExists(){

        //GIVEN
        when(userRepository.findBySpotifyId("noexiste")).thenReturn(Optional.empty());

        //WHEN + THEN
        assertThatThrownBy(() -> userService.getUserBySpotifyId("noexiste"))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);

    }

}
