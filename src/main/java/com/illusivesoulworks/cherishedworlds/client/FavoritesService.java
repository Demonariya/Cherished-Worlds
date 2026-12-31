/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.client;

import com.illusivesoulworks.cherishedworlds.config.FavoritesConfig;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.level.storage.LevelSummary;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Central client-side service for favorite queries, toggles, stable IDs, and list sorting.
 *
 * <p>Single-player worlds are keyed by their folder ID ({@link LevelSummary#getLevelId()}),
 * so renaming a world's display name preserves its favorite state.
 * Multiplayer servers are keyed by their normalized server address ({@link ServerData#ip}),
 * so renaming a server or reordering the list preserves its favorite state without
 * touching Minecraft's {@code servers.dat}.
 */
public final class FavoritesService {

    private static final FavoritesService INSTANCE = new FavoritesService();

    private final FavoritesConfig config;

    private FavoritesService() {
        this.config = new FavoritesConfig();
    }

    public static FavoritesService getInstance() {
        return INSTANCE;
    }

    public void load() {
        this.config.load();
    }

    public FavoritesConfig getConfig() {
        return this.config;
    }

    public boolean isWorldFavorite(LevelSummary summary) {
        return summary != null && isWorldFavorite(summary.getLevelId());
    }

    public boolean isWorldFavorite(String levelId) {
        return this.config.isWorldFavorite(levelId);
    }

    public boolean toggleWorldFavorite(LevelSummary summary) {
        if (summary == null) {
            return false;
        }
        return this.config.toggleWorldFavorite(summary.getLevelId());
    }

    public boolean isServerFavorite(ServerData server) {
        return server != null && this.config.isServerFavorite(stableServerId(server));
    }

    public boolean toggleServerFavorite(ServerData server) {
        if (server == null) {
            return false;
        }
        String id = stableServerId(server);
        if (id.isEmpty()) {
            return false;
        }
        return this.config.toggleServerFavorite(id);
    }

    public void recordServerJoined(ServerData server) {
        if (server == null) {
            return;
        }
        String id = stableServerId(server);
        if (!id.isEmpty()) {
            this.config.recordServerLastPlayed(id, System.currentTimeMillis());
        }
    }

    /**
     * Produces a stable, normalized identifier for a multiplayer server entry.
     * Uses the trimmed, lower-cased address so display-name renames and list
     * reordering never break favorite tracking.
     */
    public static String stableServerId(ServerData server) {
        if (server == null || server.ip == null) {
            return "";
        }
        return server.ip.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Sorts a mutable list of worlds in place:
     * <ul>
     *   <li>Favorited worlds always appear before non-favorited worlds.</li>
     *   <li>Multiple favorited worlds are ordered by {@link LevelSummary#getLastPlayed()} descending.</li>
     *   <li>Relative order among non-favorited worlds is preserved via TimSort stability.</li>
     * </ul>
     */
    public void sortWorlds(List<LevelSummary> worlds) {
        if (worlds == null || worlds.size() < 2) {
            return;
        }
        worlds.sort(worldComparator());
    }

    public Comparator<LevelSummary> worldComparator() {
        return (a, b) -> {
            boolean favA = isWorldFavorite(a);
            boolean favB = isWorldFavorite(b);
            if (favA != favB) {
                return favA ? -1 : 1;
            }
            if (favA) {
                return Long.compare(b.getLastPlayed(), a.getLastPlayed());
            }
            return 0;
        };
    }

    /**
     * Sorts a mutable list of server entries in place:
     * <ul>
     *   <li>Favorited servers always appear before non-favorited servers.</li>
     *   <li>Multiple favorited servers are ordered by recorded last-played timestamp descending.</li>
     *   <li>Relative order among non-favorited servers (and unplayed favorites) is preserved.</li>
     * </ul>
     */
    public void sortServers(List<ServerData> servers) {
        if (servers == null || servers.size() < 2) {
            return;
        }
        servers.sort((a, b) -> {
            boolean favA = isServerFavorite(a);
            boolean favB = isServerFavorite(b);
            if (favA != favB) {
                return favA ? -1 : 1;
            }
            if (favA) {
                long timeA = this.config.getServerLastPlayed(stableServerId(a));
                long timeB = this.config.getServerLastPlayed(stableServerId(b));
                return Long.compare(timeB, timeA);
            }
            return 0;
        });
    }
}
