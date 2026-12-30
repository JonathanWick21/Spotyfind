package io.github.jonathanwick21.spotyfind.config;

import io.github.jonathanwick21.spotyfind.user.SpotifyOAuth2UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SpotifyOAuth2UserService spotifyOAuth2UserService) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(spotifyOAuth2UserService)))
                //TODO (Sprint 5): CSRF desactivado en /api/** para pruebas en local
                //Con la sesion por cookie, /api/** es vulnerable a CSRF. Se resuelve a pasar a token bearers en movil
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }

}
