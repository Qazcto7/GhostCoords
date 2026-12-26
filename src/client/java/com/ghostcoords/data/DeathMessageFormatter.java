package com.ghostcoords.data;

import com.ghostcoords.config.GhostCoordsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class DeathMessageFormatter {
    private DeathMessageFormatter() {
    }

    public static Component formatDeathInfo(DeathData death) {
        if (death == null) {
            return Component.translatable("ghostcoords.prefix")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    .append(Component.translatable("ghostcoords.no_death")
                            .withStyle(ChatFormatting.GRAY));
        }

        GhostCoordsConfig cfg = GhostCoordsConfig.get();
        String currentWorld = DeathTracker.getCurrentWorldKey();
        boolean isOtherWorld = !currentWorld.equalsIgnoreCase(death.serverOrWorld());
        String coordStr = death.simpleCoords();
        Style copyInteraction = copyInteractionStyle(coordStr);

        MutableComponent message = Component.empty();

        message.append(Component.translatable("ghostcoords.header").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                .append(Component.literal("\n"));

        MutableComponent coordComp = Component.literal(
                String.format("X: %d | Y: %d | Z: %d", death.blockX(), death.blockY(), death.blockZ())
        ).withStyle(copyInteraction.applyFormats(ChatFormatting.AQUA, ChatFormatting.UNDERLINE));

        message.append(Component.translatable("ghostcoords.label.coords").withStyle(ChatFormatting.GRAY))
                .append(coordComp);

        if (cfg.showDistance() && !isOtherWorld) {
            Integer distance = computeLiveDistance(death);
            if (distance != null) {
                message.append(Component.translatable("ghostcoords.distance", distance)
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        message.append(Component.literal("\n"));

        message.append(Component.translatable("ghostcoords.label.dimension").withStyle(ChatFormatting.GRAY))
                .append(death.dimensionDisplayComponent().copy().withStyle(ChatFormatting.GREEN))
                .append(Component.literal(" (" + death.dimension() + ")\n").withStyle(ChatFormatting.DARK_GRAY));

        message.append(Component.translatable("ghostcoords.label.world").withStyle(ChatFormatting.GRAY))
                .append(death.serverOrWorldComponent().copy().withStyle(ChatFormatting.AQUA));
        if (isOtherWorld && !DeathData.DEFAULT_WORLD.equalsIgnoreCase(death.serverOrWorld())) {
            message.append(Component.translatable("ghostcoords.other_world").withStyle(ChatFormatting.YELLOW));
        }
        message.append(Component.literal("\n"));

        if (cfg.showDeathCause() && death.hasKnownCause()) {
            message.append(Component.translatable("ghostcoords.label.cause").withStyle(ChatFormatting.GRAY))
                    .append(death.causeComponent().copy().withStyle(ChatFormatting.WHITE))
                    .append(Component.literal("\n"));
        }

        if (death.hasTimestamp()) {
            message.append(Component.translatable("ghostcoords.label.time").withStyle(ChatFormatting.GRAY))
                    .append(death.timeAgoComponent().copy().withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" [").withStyle(ChatFormatting.DARK_GRAY))
                    .append(death.formattedTimeComponent().copy().withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal("]\n").withStyle(ChatFormatting.DARK_GRAY));
        }

        MutableComponent copyButton = Component.translatable("ghostcoords.button.copy")
                .withStyle(copyInteraction.applyFormats(ChatFormatting.GREEN, ChatFormatting.BOLD));

        message.append(Component.literal("  ")).append(copyButton);

        if (cfg.showTeleportButton()) {
            String tpCommand = death.teleportCommand();
            MutableComponent tpButton = Component.translatable("ghostcoords.button.tp")
                    .withStyle(Style.EMPTY
                            .applyFormats(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                            .withClickEvent(new ClickEvent.SuggestCommand(tpCommand))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.translatable("ghostcoords.button.tp.hover", tpCommand)
                                            .withStyle(ChatFormatting.AQUA)
                            )));
            message.append(Component.literal("  ")).append(tpButton);
        }

        message.append(Component.literal("\n"))
                .append(Component.translatable("ghostcoords.footer").withStyle(ChatFormatting.DARK_GRAY));

        return message;
    }

    private static Style copyInteractionStyle(String coords) {
        return Style.EMPTY
                .withClickEvent(new ClickEvent.CopyToClipboard(coords))
                .withHoverEvent(new HoverEvent.ShowText(
                        Component.translatable("ghostcoords.button.copy.hover", coords)
                                .withStyle(ChatFormatting.YELLOW)
                ));
    }

    private static Integer computeLiveDistance(DeathData death) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.level() == null || player.level().dimension() == null) {
            return null;
        }
        String currentDim = player.level().dimension().identifier().toString();
        if (!currentDim.equalsIgnoreCase(death.dimension())) {
            return null;
        }
        return death.distanceBlocksTo(player.getX(), player.getY(), player.getZ());
    }
}
