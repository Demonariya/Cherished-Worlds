# Cherished Worlds (Fabric — Minecraft 26.4)

A client-side Fabric port of [Cherished Worlds](https://github.com/illusivesoulworks/cherishedworlds) targeting **Minecraft Java Edition 26.4** (unobfuscated official Mojang mappings, Java 25).

## Features

- **Single-player world favorites**: Click the star icon on any row in the Select World screen to pin/unpin it. Favorited worlds stay at the top sorted by last-played date descending, while non-favorited worlds preserve their relative order.
- **Deletion protection**: The **Delete** button is disabled (with a clear tooltip) whenever a favorited world is selected, and restored immediately after unfavoriting.
- **Multiplayer server favorites**: Click the star icon on any server entry in the Multiplayer screen to pin/unpin it without altering `servers.dat` or server addresses. Favorited servers sort to the top by recorded last-joined timestamp descending.
- **Persistent atomic storage**: Saved immediately to `config/cherishedworlds-fabric.json` using in-memory caching (zero disk reads during rendering), atomic temp-file writes, and corrupt-file backup recovery.
- **Stable identifiers**: Worlds are keyed by folder ID (`levelId`); servers are keyed by trimmed, lower-cased address (`ip`). Renaming display names or reordering lists preserves favorites.

## Target Environment

| Component | Version |
| --- | --- |
| Minecraft Java Edition | `26.4` (unobfuscated, Official Mojang Mappings) |
| Java | `25` (`>=25`) |
| Fabric Loader | `0.20.1` |
| Fabric API | `0.169.4+26.4` |
| Fabric Loom | `1.20.2` (`net.fabricmc.fabric-loom`) |
| Gradle | `9.9.4` |
| Output Artifact | `cherishedworlds-fabric-19.0.0+26.4.jar` |

## Configuration (`config/cherishedworlds-fabric.json`)

```json
{
  "schemaVersion": 1,
  "singleplayerFavorites": ["My Survival World"],
  "multiplayerFavorites": ["play.example.com"],
  "multiplayerLastPlayed": {
    "play.example.com": 1767139200000
  }
}
```

## License & Attribution

Licensed under **LGPL-3.0-or-later**. Original project and design by **Illusive Soulworks (TheIllusiveC4)** at <https://github.com/illusivesoulworks/cherishedworlds>.
