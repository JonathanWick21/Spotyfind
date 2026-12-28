# Spotyfind

An app that saves in a personal playlist what other users of the app are listening to when you walk past them.

## Architecture Diagram

```mermaid

flowchart LR
    App[App Android]
    subgraph Server
        Backend[Backend Spring Boot]
        PostGis[(PostgreSQL + PostGIS)]
    end
    SpotifyAcc([Spotify Accounts])
    SpotifyApi([Spotify Web API])
    App -.->|"1. Login with Spotify"| Backend
    App -->|"2. Send location every X seconds"| Backend
    App -->|"5. Request my track list"| Backend
    Backend -->|"2. Store positions, tokens and tracks"| PostGis
    Backend -->|"3. Find encounters with ST_DWithin"| PostGis
    Backend -.->|"1. OAuth: get tokens"| SpotifyAcc
    Backend -.->|"4. Refresh token if expired"| SpotifyAcc
    Backend -->|"4. On encounter: current or recent track"| SpotifyApi
    Backend -.->|"5. Export playlist (optional)"| SpotifyApi
```

## How it works

When two users cross paths, Spotyfind needs to know what the other person is listening to.
Instead of polling Spotify periodically for every user, the backend queries Spotify **on demand**,
only when an encounter happens, with these fallbacks:

1. **Currently playing** track (`/me/player/currently-playing`).
2. If nothing is playing, the **most recently played** track (`/me/player/recently-played`).
3. If Spotify has nothing or the request fails, the **last track stored** in the database.

## Known limitations

- Spotify's `recently-played` endpoint only registers tracks that were listened to almost entirely,
  and can lag behind, so the fallback track may not be the very last one the user heard.
- In Spotify's Development Mode, the app can only be used by up to 5 manually allowlisted users.

## Future improvements

- **Cache**: skip the Spotify call if the user's track was checked recently (using `updatedAt`),
to reduce API calls in crowded areas.
- **Asynchronous processing**: push encounters to a queue and resolve tracks in the background,
to smooth traffic spikes and retry failed Spotify calls.
