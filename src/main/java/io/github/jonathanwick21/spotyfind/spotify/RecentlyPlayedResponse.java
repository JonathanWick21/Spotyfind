package io.github.jonathanwick21.spotyfind.spotify;

import java.util.List;

public record RecentlyPlayedResponse(
    List<PlayHistoryItem> items
) {
}
