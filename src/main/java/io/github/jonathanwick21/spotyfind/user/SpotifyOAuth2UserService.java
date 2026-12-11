package io.github.jonathanwick21.spotyfind.user;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class SpotifyOAuth2UserService extends DefaultOAuth2UserService {

    private final UserService userService;

    public SpotifyOAuth2UserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

        OAuth2User oAuth2User = super.loadUser(userRequest);

        String id = oAuth2User.getName();
        String displayName = oAuth2User.getAttribute("display_name");

        userService.registerOrUpdateUser(id, displayName);

        return oAuth2User;

    }

}
