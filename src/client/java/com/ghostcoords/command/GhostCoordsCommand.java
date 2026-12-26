package com.ghostcoords.command;

import com.ghostcoords.GhostCoordsClient;
import com.ghostcoords.compat.GhostCoordsConfigScreen;
import com.ghostcoords.data.DeathData;
import com.ghostcoords.data.DeathMessageFormatter;
import com.ghostcoords.data.DeathTracker;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class GhostCoordsCommand {
    private static final List<String> COMMAND_NAMES = List.of(
            "ghostcoords",
            "killinfo",
            "deathcoords",
            "deathinfo",
            "lastdeath"
    );

    private GhostCoordsCommand() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        for (String name : COMMAND_NAMES) {
            dispatcher.register(buildCommand(name));
        }
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildCommand(String literal) {
        return ClientCommands.literal(literal)
                .executes(GhostCoordsCommand::executeShow)
                .then(ClientCommands.literal("copy").executes(GhostCoordsCommand::executeCopy))
                .then(ClientCommands.literal("clear")
                        .executes(GhostCoordsCommand::executeClearWorld)
                        .then(ClientCommands.literal("all").executes(GhostCoordsCommand::executeClearAll)))
                .then(ClientCommands.literal("config").executes(GhostCoordsCommand::executeConfig))
                .then(ClientCommands.literal("help").executes(GhostCoordsCommand::executeHelp));
    }

    private static int executeShow(CommandContext<FabricClientCommandSource> context) {
        DeathData death = DeathTracker.getLastDeath();
        context.getSource().sendFeedback(DeathMessageFormatter.formatDeathInfo(death));
        return 1;
    }

    private static int executeCopy(CommandContext<FabricClientCommandSource> context) {
        DeathData death = DeathTracker.getLastDeath();
        if (death == null) {
            context.getSource().sendFeedback(
                    Component.translatable("ghostcoords.prefix")
                            .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                            .append(Component.translatable("ghostcoords.copy.empty")
                                    .withStyle(ChatFormatting.RED))
            );
            return 0;
        }

        String coords = death.simpleCoords();
        Minecraft mc = context.getSource().getClient();
        try {
            if (mc.keyboardHandler == null) {
                throw new IllegalStateException("KeyboardHandler is unavailable");
            }
            mc.keyboardHandler.setClipboard(coords);
        } catch (Exception e) {
            GhostCoordsClient.LOGGER.warn("[GhostCoords] Failed to copy coordinates to clipboard", e);
            context.getSource().sendFeedback(
                    Component.translatable("ghostcoords.prefix")
                            .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                            .append(Component.translatable("ghostcoords.copy.failed")
                                    .withStyle(ChatFormatting.RED))
            );
            return 0;
        }

        context.getSource().sendFeedback(
                Component.translatable("ghostcoords.prefix")
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
                        .append(Component.translatable("ghostcoords.copy.success")
                                .withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(coords)
                                .withStyle(ChatFormatting.AQUA, ChatFormatting.UNDERLINE))
        );
        return 1;
    }

    private static int executeClearWorld(CommandContext<FabricClientCommandSource> context) {
        DeathTracker.clearCurrentWorld();
        context.getSource().sendFeedback(
                Component.translatable("ghostcoords.prefix")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                        .append(Component.translatable("ghostcoords.clear.world")
                                .withStyle(ChatFormatting.GRAY))
        );
        return 1;
    }

    private static int executeClearAll(CommandContext<FabricClientCommandSource> context) {
        DeathTracker.clearAll();
        context.getSource().sendFeedback(
                Component.translatable("ghostcoords.prefix")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                        .append(Component.translatable("ghostcoords.clear.all")
                                .withStyle(ChatFormatting.GRAY))
        );
        return 1;
    }

    private static int executeConfig(CommandContext<FabricClientCommandSource> context) {
        Minecraft mc = context.getSource().getClient();
        // Schedule onto the next event-loop poll so ChatScreen finishes closing first (zero tick-event overhead)
        mc.schedule(() -> {
            if (mc.gui != null) {
                mc.gui.setScreen(new GhostCoordsConfigScreen(null));
            }
        });
        return 1;
    }

    private static int executeHelp(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(
                Component.translatable("ghostcoords.help.header").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                        .append(Component.literal("\n"))
                        .append(Component.literal("/ghostcoords").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
                        .append(Component.translatable("ghostcoords.help.show").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal("\n"))
                        .append(Component.literal("/ghostcoords copy").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
                        .append(Component.translatable("ghostcoords.help.copy").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal("\n"))
                        .append(Component.literal("/ghostcoords clear [all]").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
                        .append(Component.translatable("ghostcoords.help.clear").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal("\n"))
                        .append(Component.literal("/ghostcoords config").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
                        .append(Component.translatable("ghostcoords.help.config").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal("\n"))
                        .append(Component.translatable("ghostcoords.help.aliases").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal("\n"))
                        .append(Component.translatable("ghostcoords.help.footer").withStyle(ChatFormatting.DARK_GRAY))
        );
        return 1;
    }
}
