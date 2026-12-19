package com.ghostcoords.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.Optional;

public final class ViaFabricPlusCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger("GhostCoords");
    private static boolean initialized = false;
    private static boolean available = false;

    private static Method vfpApiMethod;
    private static Method protocolTranslationMethod;
    private static Method targetVersionNoArgMethod;
    private static Method targetVersionConnMethod;
    private static Method isKnownMethod;
    private static Method getNameMethod;
    private static Method olderThanMethod;
    private static Method equalToMethod;
    private static Object protocol113;
    private static Object nativeProtocol;

    private ViaFabricPlusCompat() {
    }

    public static boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("viafabricplus");
    }

    private static synchronized void ensureInitialized() {
        if (initialized) return;
        initialized = true;

        if (!isLoaded()) return;

        try {
            Class<?> vfpClass = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus");
            Class<?> apiClass = Class.forName("com.viaversion.viafabricplus.api.ViaFabricPlusAPI");
            Class<?> ptClass = Class.forName("com.viaversion.viafabricplus.api.protocoltranslator.ProtocolTranslation");
            Class<?> pvClass = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");

            vfpApiMethod = vfpClass.getMethod("api");
            protocolTranslationMethod = apiClass.getMethod("protocolTranslation");
            targetVersionNoArgMethod = ptClass.getMethod("targetVersion");
            targetVersionConnMethod = ptClass.getMethod("targetVersion", Connection.class);

            isKnownMethod = pvClass.getMethod("isKnown");
            getNameMethod = pvClass.getMethod("getName");
            olderThanMethod = pvClass.getMethod("olderThan", pvClass);
            equalToMethod = pvClass.getMethod("equalTo", pvClass);

            Method getClosestMethod = pvClass.getMethod("getClosest", String.class);
            protocol113 = getClosestMethod.invoke(null, "1.13");

            try {
                Class<?> ptImplClass = Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslationImpl");
                nativeProtocol = ptImplClass.getField("NATIVE_VERSION").get(null);
            } catch (Throwable ignored) {
                nativeProtocol = null;
            }

            available = true;
            LOGGER.info("[GhostCoords] ViaFabricPlus integration enabled.");
        } catch (Throwable t) {
            LOGGER.debug("[GhostCoords] ViaFabricPlus API unavailable, skipping integration", t);
            available = false;
        }
    }

    private static Object getActiveTargetVersion() {
        ensureInitialized();
        if (!available) return null;

        try {
            Minecraft mc = Minecraft.getInstance();
            // Only apply protocol translation logic on multiplayer servers
            if (mc.getCurrentServer() == null) {
                return null;
            }

            Object api = vfpApiMethod.invoke(null);
            if (api == null) return null;
            Object pt = protocolTranslationMethod.invoke(api);
            if (pt == null) return null;

            Object version = null;
            if (mc.getConnection() != null && mc.getConnection().getConnection() != null) {
                version = targetVersionConnMethod.invoke(pt, mc.getConnection().getConnection());
            }
            if (version == null) {
                version = targetVersionNoArgMethod.invoke(pt);
            }

            if (version != null && Boolean.TRUE.equals(isKnownMethod.invoke(version))) {
                return version;
            }
        } catch (Throwable t) {
            LOGGER.debug("[GhostCoords] Failed to read ViaFabricPlus target version", t);
        }
        return null;
    }

    public static Optional<String> getTranslatedServerVersionName() {
        Object version = getActiveTargetVersion();
        if (version == null) return Optional.empty();

        try {
            if (nativeProtocol != null && Boolean.TRUE.equals(equalToMethod.invoke(version, nativeProtocol))) {
                return Optional.empty();
            }
            Object nameObj = getNameMethod.invoke(version);
            if (nameObj instanceof String name && !name.isBlank()) {
                return Optional.of(name);
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    public static boolean isLegacyPre113Server() {
        Object version = getActiveTargetVersion();
        if (version == null || protocol113 == null) return false;

        try {
            return Boolean.TRUE.equals(olderThanMethod.invoke(version, protocol113));
        } catch (Throwable ignored) {
            return false;
        }
    }
}
