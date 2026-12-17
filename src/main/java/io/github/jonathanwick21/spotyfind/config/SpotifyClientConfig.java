package io.github.jonathanwick21.spotyfind.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class SpotifyClientConfig {

    @Bean
    public RestClient spotifyRestClient(RestClient.Builder builder){
        return builder
                .baseUrl("https://api.spotify.com/v1")
                .build();
    }

}
