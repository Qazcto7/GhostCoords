package com.ghostcoords.data;

import com.ghostcoords.GhostCoordsClient;
import com.ghostcoords.config.AsyncFileIO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class DeathStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DATA_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(GhostCoordsClient.MOD_ID + ".json");
    private static final Path LEGACY_DATA_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("killinfo.json");

    private DeathStorage() {
    }

    record LoadedState(
            DeathData globalLastDeath,
            Map<String, DeathData> deathsByWorld,
            Set<String> clearedWorlds,
            boolean clearedAll,
            boolean migratedFromLegacy
    ) {
        static LoadedState empty() {
            return new LoadedState(null, Map.of(), Set.of(), false, false);
        }
    }

    static LoadedState load() {
        boolean isLegacy = !Files.exists(DATA_PATH) && Files.exists(LEGACY_DATA_PATH);
        Path sourcePath = isLegacy ? LEGACY_DATA_PATH : DATA_PATH;
        if (!Files.exists(sourcePath)) {
            return LoadedState.empty();
        }

        try (Reader reader = Files.newBufferedReader(sourcePath, StandardCharsets.UTF_8)) {
            JsonModel raw = GSON.fromJson(reader, JsonModel.class);
            if (raw == null) {
                return LoadedState.empty();
            }

            Map<String, DeathData> sanitizedMap = new HashMap<>();
            if (raw.deathsByWorld != null) {
                for (Map.Entry<String, DeathData> entry : raw.deathsByWorld.entrySet()) {
                    if (entry.getKey() != null && !entry.getKey().isBlank() && entry.getValue() != null) {
                        sanitizedMap.put(entry.getKey(), sanitize(entry.getValue()));
                    }
                }
            }

            DeathData global = (raw.globalLastDeath != null) ? sanitize(raw.globalLastDeath) : null;
            if (global == null && !sanitizedMap.isEmpty()) {
                global = sanitizedMap.values().stream()
                        .max(Comparator.comparingLong(DeathData::timestamp))
                        .orElse(null);
            }

            Set<String> clearedWorlds = new HashSet<>();
            if (raw.clearedWorlds != null) {
                for (String key : raw.clearedWorlds) {
                    if (key != null && !key.isBlank()) {
                        clearedWorlds.add(key);
                    }
                }
            }

            return new LoadedState(global, sanitizedMap, clearedWorlds, raw.cleared, isLegacy);
        } catch (Exception e) {
            GhostCoordsClient.LOGGER.error("[GhostCoords] Failed to load death data from {}", sourcePath.getFileName(), e);
            return LoadedState.empty();
        }
    }

    static void saveAsync(DeathData globalLastDeath, Map<String, DeathData> deathsByWorld, Set<String> clearedWorlds, boolean clearedAll) {
        JsonModel snapshot = new JsonModel();
        snapshot.globalLastDeath = globalLastDeath;
        snapshot.deathsByWorld = new HashMap<>(deathsByWorld);
        snapshot.clearedWorlds = new HashSet<>(clearedWorlds);
        snapshot.cleared = clearedAll;

        AsyncFileIO.writeAtomicUtf8Async(DATA_PATH, GSON.toJson(snapshot));
    }

    private static DeathData sanitize(DeathData raw) {
        return new DeathData(
                raw.x(),
                raw.y(),
                raw.z(),
                raw.dimension(),
                raw.cause(),
                raw.timestamp(),
                raw.serverOrWorld()
        );
    }

    private static final class JsonModel {
        DeathData globalLastDeath;
        Map<String, DeathData> deathsByWorld;
        Set<String> clearedWorlds;
        boolean cleared;
    }
}
