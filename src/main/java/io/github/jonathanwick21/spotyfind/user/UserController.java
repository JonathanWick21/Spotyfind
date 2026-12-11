package io.github.jonathanwick21.spotyfind.user;


import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @GetMapping("/api/hello")
    public String hello(@AuthenticationPrincipal OAuth2User user) {
        String name = user.getAttribute("display_name") != null
                ? user.getAttribute("display_name")
                : user.getAttribute("id");
        return "Hola " + name;
    }

}
