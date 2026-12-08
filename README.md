# Spotyfind

An app that saves in a personal playlist what other users of the app are listening when you walk past them.

Una aplicación que guarda en una playlist personal lo que otros usuarios de la aplicación que te cruces están escuchando en ese momento.


## Architecture Diagram

```mermaid

flowchart LR
    App[App Android]
    subgraph Servidor
        Backend[Backend Spring Boot]
        PostGis[(PostgreSQL + PostGIS)]
    end
    SpotifyAcc([Spotify Accounts])
    SpotifyApi([Spotify Web API])
    App -.->|"1. Login en Spotify"| Backend
    App -->|"2. Envía la ubicación cada X segundos"| Backend
    App -->|"5. Pide su lista de canciones"| Backend
    Backend -->|"Guarda tokens, posiciones y canciones"| PostGis
    Backend -->|"4. Busca cruces con ST_DWithin"| PostGis
    Backend -.->|"1. OAuth: obtiene tokens"| SpotifyAcc
    Backend -.->|"3. Renueva el token si caduca"| SpotifyAcc
    Backend -->|"3. ¿Qué está sonando? (cada X segundos)"| SpotifyApi
    Backend -.->|"5. Exporta la playlist (opcional)"| SpotifyApi
```