package com.ghostcoords.compat;

import com.ghostcoords.config.GhostCoordsConfig;
import com.ghostcoords.data.DeathTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class GhostCoordsConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 240;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING = 24;

    private final Screen parent;

    public GhostCoordsConfigScreen(Screen parent) {
        super(Component.translatable("ghostcoords.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        GhostCoordsConfig cfg = GhostCoordsConfig.get();
        int centerX = (this.width - BUTTON_WIDTH) / 2;
        int y = Math.max(44, this.height / 5);

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.autoShowOnDeath())
                        .withTooltip(value -> Tooltip.create(Component.translatable("ghostcoords.config.auto_show.tooltip")))
                        .create(
                                centerX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("ghostcoords.config.auto_show"),
                                (button, value) -> GhostCoordsConfig.update(c -> c.withAutoShowOnDeath(value))
                        )
        );
        y += SPACING;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.showTeleportButton())
                        .withTooltip(value -> Tooltip.create(Component.translatable("ghostcoords.config.show_tp.tooltip")))
                        .create(
                                centerX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("ghostcoords.config.show_tp"),
                                (button, value) -> GhostCoordsConfig.update(c -> c.withShowTeleportButton(value))
                        )
        );
        y += SPACING;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.showDeathCause())
                        .withTooltip(value -> Tooltip.create(Component.translatable("ghostcoords.config.show_cause.tooltip")))
                        .create(
                                centerX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("ghostcoords.config.show_cause"),
                                (button, value) -> GhostCoordsConfig.update(c -> c.withShowDeathCause(value))
                        )
        );
        y += SPACING;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.showDistance())
                        .withTooltip(value -> Tooltip.create(Component.translatable("ghostcoords.config.show_distance.tooltip")))
                        .create(
                                centerX, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("ghostcoords.config.show_distance"),
                                (button, value) -> GhostCoordsConfig.update(c -> c.withShowDistance(value))
                        )
        );
        y += SPACING + 8;

        boolean hasData = DeathTracker.hasAnySavedDeath();
        Button clearButton = this.addRenderableWidget(
                Button.builder(
                                Component.translatable(hasData ? "ghostcoords.config.clear_data" : "ghostcoords.config.clear_empty")
                                        .withStyle(hasData ? ChatFormatting.RED : ChatFormatting.GRAY),
                                button -> {
                                    DeathTracker.clearAll();
                                    button.setMessage(Component.translatable("ghostcoords.config.cleared").withStyle(ChatFormatting.GREEN));
                                    button.active = false;
                                }
                        )
                        .bounds(centerX, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                        .tooltip(Tooltip.create(Component.translatable("ghostcoords.config.clear_data.tooltip")))
                        .build()
        );
        clearButton.active = hasData;

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .bounds((this.width - 200) / 2, this.height - 32, 200, BUTTON_HEIGHT)
                        .build()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFF55FFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
