package com.ghostcoords;

import com.ghostcoords.command.GhostCoordsCommand;
import com.ghostcoords.config.AsyncFileIO;
import com.ghostcoords.config.GhostCoordsConfig;
import com.ghostcoords.data.DeathTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GhostCoordsClient implements ClientModInitializer {
    public static final String MOD_ID = "ghostcoords";
    public static final Logger LOGGER = LoggerFactory.getLogger("GhostCoords");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[GhostCoords] Initializing client mod...");

        GhostCoordsConfig.load();
        DeathTracker.init();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                GhostCoordsCommand.register(dispatcher)
        );

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> AsyncFileIO.shutdownAndFlush());

        LOGGER.info("[GhostCoords] Ready! Use /ghostcoords or /killinfo in chat.");
    }
}
