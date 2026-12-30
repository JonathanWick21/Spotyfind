package io.github.jonathanwick21.spotyfind.user;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(String spotifyId) {
        super("User not found: " + spotifyId);
    }
}
