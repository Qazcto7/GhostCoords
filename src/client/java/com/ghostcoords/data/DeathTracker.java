package com.ghostcoords.data;

import com.ghostcoords.GhostCoordsClient;
import com.ghostcoords.config.GhostCoordsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class DeathTracker {
    private static final long DEDUP_WINDOW_MS = 2500L;
    private static final double DEDUP_DISTANCE_SQ = 9.0;

    private static DeathData globalLastDeath = null;
    private static final Map<String, DeathData> deathsByWorld = new HashMap<>();
    private static final Set<String> clearedWorlds = new HashSet<>();
    private static boolean clearedAll = false;

    private DeathTracker() {
    }

    public static synchronized void init() {
        DeathStorage.LoadedState state = DeathStorage.load();
        globalLastDeath = state.globalLastDeath();
        deathsByWorld.clear();
        deathsByWorld.putAll(state.deathsByWorld());
        clearedWorlds.clear();
        clearedWorlds.addAll(state.clearedWorlds());
        clearedAll = state.clearedAll();

        if (state.migratedFromLegacy()) {
            persistAsync();
            GhostCoordsClient.LOGGER.info("[GhostCoords] Migrated legacy killinfo.json data to ghostcoords.json");
        }
    }

    public static synchronized void recordDeath(LocalPlayer player, Component causeComponent) {
        if (player == null) return;

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        String dimension = (player.level() != null && player.level().dimension() != null)
                ? player.level().dimension().identifier().toString()
                : DeathData.DEFAULT_DIMENSION;
        String cause = (causeComponent != null) ? causeComponent.getString().trim() : "";
        long now = System.currentTimeMillis();
        String worldKey = getCurrentWorldKey();

        clearedAll = false;
        clearedWorlds.remove(worldKey);

        DeathData previous = deathsByWorld.get(worldKey);
        if (previous == null) {
            previous = globalLastDeath;
        }

        // Prevent duplicate triggers for the exact same death event (World + Dimension + Distance + Time)
        if (previous != null
                && worldKey.equalsIgnoreCase(previous.serverOrWorld())
                && dimension.equalsIgnoreCase(previous.dimension())
                && previous.distanceSquaredTo(x, y, z) < DEDUP_DISTANCE_SQ
                && (now - previous.timestamp()) < DEDUP_WINDOW_MS) {
            if (!cause.isBlank() && !previous.hasDetailedCause()) {
                DeathData updated = previous.withCause(cause);
                globalLastDeath = updated;
                deathsByWorld.put(worldKey, updated);
                persistAsync();
            }
            return;
        }

        DeathData data = new DeathData(x, y, z, dimension, cause, now, worldKey);
        globalLastDeath = data;
        deathsByWorld.put(worldKey, data);
        persistAsync();

        GhostCoordsClient.LOGGER.info("[GhostCoords] Death recorded at X:{} Y:{} Z:{} ({}) - {}",
                data.blockX(), data.blockY(), data.blockZ(), dimension, worldKey);

        if (GhostCoordsConfig.get().autoShowOnDeath()) {
            try {
                player.sendSystemMessage(DeathMessageFormatter.formatDeathInfo(data));
            } catch (Exception e) {
                GhostCoordsClient.LOGGER.debug("[GhostCoords] Failed to auto-display death info", e);
            }
        }
    }

    public static synchronized DeathData getLastDeath() {
        String worldKey = getCurrentWorldKey();
        if (clearedAll || clearedWorlds.contains(worldKey)) {
            return null;
        }

        DeathData worldDeath = deathsByWorld.get(worldKey);
        if (worldDeath != null) {
            return worldDeath;
        }

        // Fallback to vanilla Minecraft's client-side last death location (Recovery Compass data)
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            try {
                Optional<GlobalPos> vanillaDeathOpt = mc.player.getLastDeathLocation();
                if (vanillaDeathOpt.isPresent()) {
                    GlobalPos globalPos = vanillaDeathOpt.get();
                    BlockPos pos = globalPos.pos();
                    String dim = globalPos.dimension().identifier().toString();
                    // Use timestamp = 0L so we never display a fake "Just now" time for old vanilla deaths
                    DeathData recovered = new DeathData(
                            pos.getX() + 0.5,
                            pos.getY(),
                            pos.getZ() + 0.5,
                            dim,
                            DeathData.VANILLA_CAUSE_SENTINEL,
                            0L,
                            worldKey
                    );
                    globalLastDeath = recovered;
                    deathsByWorld.put(worldKey, recovered);
                    persistAsync();
                    return recovered;
                }
            } catch (Exception ignored) {
            }
        }

        return globalLastDeath;
    }

    public static synchronized boolean hasAnySavedDeath() {
        return !deathsByWorld.isEmpty() || globalLastDeath != null;
    }

    public static synchronized void clearCurrentWorld() {
        String worldKey = getCurrentWorldKey();
        deathsByWorld.remove(worldKey);
        clearedWorlds.add(worldKey);
        if (globalLastDeath != null && worldKey.equalsIgnoreCase(globalLastDeath.serverOrWorld())) {
            globalLastDeath = deathsByWorld.values().stream()
                    .max(Comparator.comparingLong(DeathData::timestamp))
                    .orElse(null);
        }
        persistAsync();
    }

    public static synchronized void clearAll() {
        globalLastDeath = null;
        deathsByWorld.clear();
        clearedWorlds.clear();
        clearedAll = true;
        persistAsync();
    }

    public static String getCurrentWorldKey() {
        try {
            Minecraft mc = Minecraft.getInstance();
            ServerData server = mc.getCurrentServer();
            if (server != null && server.ip != null && !server.ip.isBlank()) {
                return "multiplayer:" + server.ip.trim().toLowerCase(Locale.ROOT);
            }
            IntegratedServer singleplayer = mc.getSingleplayerServer();
            if (singleplayer != null) {
                Path rootPath = singleplayer.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
                Path folderName = rootPath.getFileName();
                if (folderName != null && !folderName.toString().isBlank()) {
                    return "singleplayer:" + folderName;
                }
                if (singleplayer.getWorldData() != null) {
                    return "singleplayer:" + singleplayer.getWorldData().getLevelName();
                }
            }
            if (mc.level != null && mc.level.dimension() != null) {
                return "world:" + mc.level.dimension().identifier();
            }
        } catch (Exception ignored) {
        }
        return DeathData.DEFAULT_WORLD;
    }

    private static void persistAsync() {
        DeathStorage.saveAsync(globalLastDeath, deathsByWorld, clearedWorlds, clearedAll);
    }
}
