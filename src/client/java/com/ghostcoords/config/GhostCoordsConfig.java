package com.ghostcoords.config;

import com.ghostcoords.GhostCoordsClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.UnaryOperator;

public record GhostCoordsConfig(
        boolean autoShowOnDeath,
        boolean showTeleportButton,
        boolean showDeathCause,
        boolean showDistance
) {
    public static final GhostCoordsConfig DEFAULT = new GhostCoordsConfig(false, true, true, true);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(GhostCoordsClient.MOD_ID + "-config.json");

    private static volatile GhostCoordsConfig current = DEFAULT;

    public static GhostCoordsConfig get() {
        return current;
    }

    public static synchronized void update(UnaryOperator<GhostCoordsConfig> updater) {
        GhostCoordsConfig next = updater.apply(current);
        if (next != null && !next.equals(current)) {
            current = next;
            saveAsync(next);
        }
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG_PATH)) {
            current = DEFAULT;
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonModel raw = GSON.fromJson(reader, JsonModel.class);
            if (raw == null) {
                current = DEFAULT;
                return;
            }
            current = new GhostCoordsConfig(
                    raw.autoShowOnDeath != null ? raw.autoShowOnDeath : DEFAULT.autoShowOnDeath,
                    raw.showTeleportButton != null ? raw.showTeleportButton : DEFAULT.showTeleportButton,
                    raw.showDeathCause != null ? raw.showDeathCause : DEFAULT.showDeathCause,
                    raw.showDistance != null ? raw.showDistance : DEFAULT.showDistance
            );
        } catch (Exception e) {
            GhostCoordsClient.LOGGER.error("[GhostCoords] Failed to load config, using defaults", e);
            current = DEFAULT;
        }
    }

    private static void saveAsync(GhostCoordsConfig snapshot) {
        AsyncFileIO.writeAtomicUtf8Async(CONFIG_PATH, GSON.toJson(snapshot));
    }

    public GhostCoordsConfig withAutoShowOnDeath(boolean value) {
        return new GhostCoordsConfig(value, showTeleportButton, showDeathCause, showDistance);
    }

    public GhostCoordsConfig withShowTeleportButton(boolean value) {
        return new GhostCoordsConfig(autoShowOnDeath, value, showDeathCause, showDistance);
    }

    public GhostCoordsConfig withShowDeathCause(boolean value) {
        return new GhostCoordsConfig(autoShowOnDeath, showTeleportButton, value, showDistance);
    }

    public GhostCoordsConfig withShowDistance(boolean value) {
        return new GhostCoordsConfig(autoShowOnDeath, showTeleportButton, showDeathCause, value);
    }

    private static final class JsonModel {
        Boolean autoShowOnDeath;
        Boolean showTeleportButton;
        Boolean showDeathCause;
        Boolean showDistance;
    }
}
