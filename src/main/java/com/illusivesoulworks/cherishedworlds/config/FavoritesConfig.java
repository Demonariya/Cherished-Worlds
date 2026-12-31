/*
 * Copyright (C) 2018-2026 Illusive Soulworks
 *
 * LGPL-3.0-or-later. See LICENSE and COPYING.LESSER.
 */

package com.illusivesoulworks.cherishedworlds.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.illusivesoulworks.cherishedworlds.CherishedWorldsMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Persistent JSON configuration stored at {@code config/cherishedworlds-fabric.json}.
 *
 * <p>Favorites are stored purely in memory after initial load so GUI rendering
 * performs zero disk I/O. Every mutation persists immediately using an atomic
 * temp-file swap with graceful fallback if the filesystem does not support atomic moves.
 */
public final class FavoritesConfig {

    public static final int CURRENT_SCHEMA_VERSION = 1;
    private static final String FILE_NAME = "cherishedworlds-fabric.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path configPath;
    private Data data;

    public FavoritesConfig() {
        this(FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME));
    }

    public FavoritesConfig(Path configPath) {
        this.configPath = configPath;
        this.data = new Data();
    }

    public Path getConfigPath() {
        return this.configPath;
    }

    public synchronized void load() {
        if (!Files.exists(this.configPath)) {
            this.data = new Data();
            return;
        }

        try (Reader reader = Files.newBufferedReader(this.configPath, StandardCharsets.UTF_8)) {
            Data loaded = GSON.fromJson(reader, Data.class);
            if (loaded == null) {
                this.data = new Data();
            } else {
                this.data = sanitize(loaded);
            }
        } catch (JsonParseException | IOException ex) {
            CherishedWorldsMod.LOGGER.error(
                "Failed to read {}. Backing up corrupted file and starting with defaults.",
                this.configPath, ex
            );
            backupCorruptedFile();
            this.data = new Data();
        }
    }

    public synchronized void save() {
        try {
            Path parent = this.configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Data snapshot = sanitize(this.data);
            snapshot.schemaVersion = CURRENT_SCHEMA_VERSION;

            Path tempFile = this.configPath.resolveSibling(this.configPath.getFileName().toString() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                GSON.toJson(snapshot, writer);
            }

            try {
                Files.move(tempFile, this.configPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tempFile, this.configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            CherishedWorldsMod.LOGGER.error("Failed to save favorites config to {}", this.configPath, ex);
        }
    }

    public synchronized boolean isWorldFavorite(String worldId) {
        return worldId != null && !worldId.isBlank() && this.data.singleplayerFavorites.contains(worldId);
    }

    public synchronized boolean toggleWorldFavorite(String worldId) {
        if (worldId == null || worldId.isBlank()) {
            return false;
        }
        boolean added;
        if (!this.data.singleplayerFavorites.remove(worldId)) {
            this.data.singleplayerFavorites.add(worldId);
            added = true;
        } else {
            added = false;
        }
        save();
        return added;
    }

    public synchronized boolean isServerFavorite(String serverId) {
        return serverId != null && !serverId.isBlank() && this.data.multiplayerFavorites.contains(serverId);
    }

    public synchronized boolean toggleServerFavorite(String serverId) {
        if (serverId == null || serverId.isBlank()) {
            return false;
        }
        boolean added;
        if (!this.data.multiplayerFavorites.remove(serverId)) {
            this.data.multiplayerFavorites.add(serverId);
            added = true;
        } else {
            added = false;
        }
        save();
        return added;
    }

    public synchronized long getServerLastPlayed(String serverId) {
        if (serverId == null || serverId.isBlank()) {
            return 0L;
        }
        return this.data.multiplayerLastPlayed.getOrDefault(serverId, 0L);
    }

    public synchronized void recordServerLastPlayed(String serverId, long epochMillis) {
        if (serverId == null || serverId.isBlank()) {
            return;
        }
        this.data.multiplayerLastPlayed.put(serverId, Math.max(0L, epochMillis));
        save();
    }

    public synchronized Set<String> getSingleplayerFavoritesView() {
        return Set.copyOf(this.data.singleplayerFavorites);
    }

    public synchronized Set<String> getMultiplayerFavoritesView() {
        return Set.copyOf(this.data.multiplayerFavorites);
    }

    private void backupCorruptedFile() {
        try {
            Path backup = this.configPath.resolveSibling(this.configPath.getFileName().toString() + ".corrupt.bak");
            Files.copy(this.configPath, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            CherishedWorldsMod.LOGGER.warn("Could not create backup of corrupted config at {}", this.configPath, ex);
        }
    }

    private static Data sanitize(Data raw) {
        Data clean = new Data();
        clean.schemaVersion = raw.schemaVersion > 0 ? raw.schemaVersion : CURRENT_SCHEMA_VERSION;
        if (raw.singleplayerFavorites != null) {
            for (String entry : raw.singleplayerFavorites) {
                if (entry != null && !entry.isBlank()) {
                    clean.singleplayerFavorites.add(entry.trim());
                }
            }
        }
        if (raw.multiplayerFavorites != null) {
            for (String entry : raw.multiplayerFavorites) {
                if (entry != null && !entry.isBlank()) {
                    clean.multiplayerFavorites.add(entry.trim());
                }
            }
        }
        if (raw.multiplayerLastPlayed != null) {
            for (Map.Entry<String, Long> e : raw.multiplayerLastPlayed.entrySet()) {
                String key = e.getKey();
                Long value = e.getValue();
                if (key != null && !key.isBlank() && value != null && value >= 0L) {
                    clean.multiplayerLastPlayed.put(key.trim(), value);
                }
            }
        }
        return clean;
    }

    /**
     * Serializable JSON schema for {@code config/cherishedworlds-fabric.json}.
     */
    public static final class Data {
        public int schemaVersion = CURRENT_SCHEMA_VERSION;
        public Set<String> singleplayerFavorites = new LinkedHashSet<>();
        public Set<String> multiplayerFavorites = new LinkedHashSet<>();
        public Map<String, Long> multiplayerLastPlayed = new LinkedHashMap<>();
    }
}
