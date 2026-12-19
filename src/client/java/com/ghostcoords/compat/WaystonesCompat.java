package com.ghostcoords.compat;

import com.ghostcoords.data.DeathData;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Optional;

public final class WaystonesCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger("GhostCoords");
    private static boolean initialized = false;
    private static boolean available = false;

    private static Method getActivatedWaystonesMethod;
    private static Method isValidMethod;
    private static Method getDimensionMethod;
    private static Method getPosMethod;
    private static Method getEffectiveNameMethod;
    private static Method getNameMethod;

    public record NearestWaystone(String name, BlockPos pos, int distanceBlocks) {
        public String simpleCoords() {
            return pos.getX() + " " + pos.getY() + " " + pos.getZ();
        }
    }

    private WaystonesCompat() {
    }

    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("waystones");
    }

    private static synchronized void ensureInitialized() {
        if (initialized) return;
        initialized = true;

        if (!isLoaded()) return;

        try {
            Class<?> apiClass = Class.forName("net.blay09.mods.waystones.api.WaystonesAPI");
            Class<?> waystoneClass = Class.forName("net.blay09.mods.waystones.api.Waystone");

            getActivatedWaystonesMethod = apiClass.getMethod("getActivatedWaystones", Player.class);
            isValidMethod = waystoneClass.getMethod("isValid");
            getDimensionMethod = waystoneClass.getMethod("getDimension");
            getPosMethod = waystoneClass.getMethod("getPos");
            getEffectiveNameMethod = waystoneClass.getMethod("getEffectiveName");
            getNameMethod = waystoneClass.getMethod("getName");
            available = true;
            LOGGER.info("[GhostCoords] Waystones integration enabled.");
        } catch (Throwable t) {
            LOGGER.debug("[GhostCoords] Waystones API unavailable, skipping integration", t);
            available = false;
        }
    }

    public static Optional<NearestWaystone> findNearestWaystone(LocalPlayer player, DeathData death) {
        if (player == null || death == null) return Optional.empty();
        ensureInitialized();
        if (!available) return Optional.empty();

        try {
            Object raw = getActivatedWaystonesMethod.invoke(null, player);
            if (!(raw instanceof Collection<?> waystones) || waystones.isEmpty()) {
                return Optional.empty();
            }

            NearestWaystone best = null;
            double bestDistSq = Double.MAX_VALUE;
            String deathDim = death.getDimension();

            for (Object ws : waystones) {
                if (ws == null) continue;
                Object validObj = isValidMethod.invoke(ws);
                if (validObj instanceof Boolean valid && !valid) continue;

                Object dimObj = getDimensionMethod.invoke(ws);
                if (!(dimObj instanceof ResourceKey<?> dimKey)) continue;
                if (!deathDim.equalsIgnoreCase(dimKey.identifier().toString())) continue;

                Object posObj = getPosMethod.invoke(ws);
                if (!(posObj instanceof BlockPos pos)) continue;

                double dx = (pos.getX() + 0.5) - death.getX();
                double dy = pos.getY() - death.getY();
                double dz = (pos.getZ() + 0.5) - death.getZ();
                double distSq = dx * dx + dy * dy + dz * dz;

                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    String wsName = extractWaystoneName(ws);
                    best = new NearestWaystone(wsName, pos, (int) Math.round(Math.sqrt(distSq)));
                }
            }

            return Optional.ofNullable(best);
        } catch (Throwable t) {
            LOGGER.debug("[GhostCoords] Failed to query nearest waystone", t);
            return Optional.empty();
        }
    }

    private static String extractWaystoneName(Object waystone) {
        try {
            Object comp = getEffectiveNameMethod.invoke(waystone);
            if (comp instanceof Component c) {
                String s = c.getString().trim();
                if (!s.isBlank()) return s;
            }
        } catch (Throwable ignored) {
        }
        try {
            Object comp = getNameMethod.invoke(waystone);
            if (comp instanceof Component c) {
                String s = c.getString().trim();
                if (!s.isBlank()) return s;
            }
        } catch (Throwable ignored) {
        }
        return "Waystone";
    }
}
