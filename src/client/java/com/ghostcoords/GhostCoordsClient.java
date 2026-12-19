package com.ghostcoords;

import com.ghostcoords.command.GhostCoordsCommand;
import com.ghostcoords.compat.GhostCoordsConfigScreen;
import com.ghostcoords.config.GhostCoordsConfig;
import com.ghostcoords.data.DeathTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GhostCoordsClient implements ClientModInitializer {
    public static final String MOD_ID = "ghostcoords";
    public static final Logger LOGGER = LoggerFactory.getLogger("GhostCoords");

    private static boolean openConfigScreenNextTick = false;

    public static void requestOpenConfigScreen() {
        openConfigScreenNextTick = true;
    }

    @Override
    public void onInitializeClient() {
        LOGGER.info("[GhostCoords] Initializing client mod...");

        GhostCoordsConfig.load();
        DeathTracker.init();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            GhostCoordsCommand.register(dispatcher);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openConfigScreenNextTick) {
                openConfigScreenNextTick = false;
                if (client.gui != null) {
                    client.gui.setScreen(new GhostCoordsConfigScreen(null));
                }
            }
        });

        LOGGER.info("[GhostCoords] Ready! Use /ghostcoords or /killinfo in chat.");
    }
}
