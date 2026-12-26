package com.ghostcoords.data;

import net.minecraft.network.chat.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record DeathData(
        double x,
        double y,
        double z,
        String dimension,
        String cause,
        long timestamp,
        String serverOrWorld
) {
    public static final String VANILLA_CAUSE_SENTINEL = "__vanilla__";
    public static final String DEFAULT_DIMENSION = "minecraft:overworld";
    public static final String DEFAULT_WORLD = "default";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss dd.MM.yyyy")
            .withZone(ZoneId.systemDefault());

    public DeathData {
        x = Double.isFinite(x) ? x : 0.0;
        y = Double.isFinite(y) ? y : 0.0;
        z = Double.isFinite(z) ? z : 0.0;
        dimension = (dimension != null && !dimension.isBlank()) ? dimension.trim() : DEFAULT_DIMENSION;
        cause = (cause != null && !cause.isBlank()) ? cause.trim() : "";
        timestamp = Math.max(0L, timestamp);
        serverOrWorld = (serverOrWorld != null && !serverOrWorld.isBlank()) ? serverOrWorld.trim() : DEFAULT_WORLD;
    }

    public DeathData withCause(String newCause) {
        return new DeathData(x, y, z, dimension, newCause, timestamp, serverOrWorld);
    }

    public int blockX() {
        return (int) Math.floor(x);
    }

    public int blockY() {
        return (int) Math.floor(y);
    }

    public int blockZ() {
        return (int) Math.floor(z);
    }

    public boolean hasTimestamp() {
        return timestamp > 0L;
    }

    public boolean hasKnownCause() {
        return !cause.isEmpty()
                && !cause.equalsIgnoreCase("Bilinmiyor")
                && !cause.equalsIgnoreCase("Unknown");
    }

    public boolean hasDetailedCause() {
        return hasKnownCause() && !VANILLA_CAUSE_SENTINEL.equals(cause);
    }

    public int distanceBlocksTo(double px, double py, double pz) {
        double dx = x - px;
        double dy = y - py;
        double dz = z - pz;
        return (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
    }

    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = x - px;
        double dy = y - py;
        double dz = z - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    public String simpleCoords() {
        return blockX() + " " + blockY() + " " + blockZ();
    }

    public String teleportCommand() {
        return String.format("/execute in %s run tp @s %d %d %d", dimension, blockX(), blockY(), blockZ());
    }

    public Component causeComponent() {
        if (VANILLA_CAUSE_SENTINEL.equals(cause)) {
            return Component.translatable("ghostcoords.cause.vanilla");
        }
        return Component.literal(cause);
    }

    public Component serverOrWorldComponent() {
        if (DEFAULT_WORLD.equalsIgnoreCase(serverOrWorld)) {
            return Component.translatable("ghostcoords.world.unknown");
        }
        if (serverOrWorld.startsWith("multiplayer:")) {
            return Component.translatable("ghostcoords.world.server", serverOrWorld.substring("multiplayer:".length()));
        }
        if (serverOrWorld.startsWith("singleplayer:")) {
            return Component.translatable("ghostcoords.world.singleplayer", serverOrWorld.substring("singleplayer:".length()));
        }
        if (serverOrWorld.startsWith("world:")) {
            return Component.translatable("ghostcoords.world.generic", serverOrWorld.substring("world:".length()));
        }
        return Component.literal(serverOrWorld);
    }

    public Component dimensionDisplayComponent() {
        return switch (dimension.toLowerCase(Locale.ROOT)) {
            case "minecraft:overworld", "overworld" -> Component.translatable("ghostcoords.dimension.overworld");
            case "minecraft:the_nether", "the_nether", "nether" -> Component.translatable("ghostcoords.dimension.nether");
            case "minecraft:the_end", "the_end", "end" -> Component.translatable("ghostcoords.dimension.end");
            default -> Component.literal(dimension);
        };
    }

    public Component formattedTimeComponent() {
        if (!hasTimestamp()) {
            return Component.translatable("ghostcoords.time.unknown");
        }
        try {
            return Component.literal(FORMATTER.format(Instant.ofEpochMilli(timestamp)));
        } catch (Exception e) {
            return Component.translatable("ghostcoords.time.unknown");
        }
    }

    public Component timeAgoComponent() {
        long elapsedMillis = Math.max(0L, System.currentTimeMillis() - timestamp);
        long seconds = elapsedMillis / 1000L;
        if (seconds < 5L) {
            return Component.translatable("ghostcoords.time.just_now");
        }
        if (seconds < 60L) {
            return Component.translatable("ghostcoords.time.seconds_ago", seconds);
        }
        long minutes = seconds / 60L;
        if (minutes < 60L) {
            return Component.translatable("ghostcoords.time.minutes_ago", minutes);
        }
        long hours = minutes / 60L;
        if (hours < 24L) {
            return Component.translatable("ghostcoords.time.hours_ago", hours);
        }
        return Component.translatable("ghostcoords.time.days_ago", hours / 24L);
    }
}
