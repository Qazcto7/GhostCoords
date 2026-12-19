package com.ghostcoords.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class GhostCoordsConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("GhostCoords");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("ghostcoords-config.json");

    private static GhostCoordsConfig instance = new GhostCoordsConfig();

    public boolean autoShowOnDeath = false;
    public boolean showTeleportButton = true;
    public boolean showDeathCause = true;
    public boolean waystonesIntegration = true;
    public boolean viaFabricPlusIntegration = true;

    public static synchronized GhostCoordsConfig get() {
        return instance;
    }

    public static synchronized void load() {
        if (!Files.exists(CONFIG_PATH)) {
            instance = new GhostCoordsConfig();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            GhostCoordsConfig loaded = GSON.fromJson(reader, GhostCoordsConfig.class);
            instance = (loaded != null) ? loaded : new GhostCoordsConfig();
        } catch (Exception e) {
            LOGGER.error("[GhostCoords] Failed to load config, using defaults", e);
            instance = new GhostCoordsConfig();
        }
    }

    public static synchronized void save() {
        try {
            if (CONFIG_PATH.getParent() != null) {
                Files.createDirectories(CONFIG_PATH.getParent());
            }
            Path tempPath = CONFIG_PATH.resolveSibling("ghostcoords-config.json.tmp");
            try (Writer writer = Files.newBufferedWriter(tempPath)) {
                GSON.toJson(instance, writer);
            }
            try {
                Files.move(tempPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception moveEx) {
                Files.move(tempPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            LOGGER.error("[GhostCoords] Failed to save config", e);
        }
    }
}
