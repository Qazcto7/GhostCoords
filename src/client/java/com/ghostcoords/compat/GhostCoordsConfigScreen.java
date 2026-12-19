package com.ghostcoords.compat;

import com.ghostcoords.config.GhostCoordsConfig;
import com.ghostcoords.data.DeathTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class GhostCoordsConfigScreen extends Screen {
    private final Screen parent;

    public GhostCoordsConfigScreen(Screen parent) {
        super(Component.translatable("ghostcoords.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        GhostCoordsConfig cfg = GhostCoordsConfig.get();
        int buttonWidth = 240;
        int buttonHeight = 20;
        int spacing = 24;
        int centerX = (this.width - buttonWidth) / 2;
        int y = Math.max(40, this.height / 6);

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.autoShowOnDeath)
                        .create(
                                centerX, y, buttonWidth, buttonHeight,
                                Component.translatable("ghostcoords.config.auto_show"),
                                (button, value) -> {
                                    cfg.autoShowOnDeath = value;
                                    GhostCoordsConfig.save();
                                }
                        )
        );
        y += spacing;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.showTeleportButton)
                        .create(
                                centerX, y, buttonWidth, buttonHeight,
                                Component.translatable("ghostcoords.config.show_tp"),
                                (button, value) -> {
                                    cfg.showTeleportButton = value;
                                    GhostCoordsConfig.save();
                                }
                        )
        );
        y += spacing;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.showDeathCause)
                        .create(
                                centerX, y, buttonWidth, buttonHeight,
                                Component.translatable("ghostcoords.config.show_cause"),
                                (button, value) -> {
                                    cfg.showDeathCause = value;
                                    GhostCoordsConfig.save();
                                }
                        )
        );
        y += spacing;

        CycleButton<Boolean> waystonesBtn = this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.waystonesIntegration)
                        .create(
                                centerX, y, buttonWidth, buttonHeight,
                                Component.translatable("ghostcoords.config.waystones"),
                                (button, value) -> {
                                    cfg.waystonesIntegration = value;
                                    GhostCoordsConfig.save();
                                }
                        )
        );
        waystonesBtn.active = WaystonesCompat.isLoaded();
        y += spacing;

        CycleButton<Boolean> viaBtn = this.addRenderableWidget(
                CycleButton.onOffBuilder(cfg.viaFabricPlusIntegration)
                        .create(
                                centerX, y, buttonWidth, buttonHeight,
                                Component.translatable("ghostcoords.config.viafabricplus"),
                                (button, value) -> {
                                    cfg.viaFabricPlusIntegration = value;
                                    GhostCoordsConfig.save();
                                }
                        )
        );
        viaBtn.active = ViaFabricPlusCompat.isLoaded();
        y += spacing + 8;

        this.addRenderableWidget(
                Button.builder(
                                Component.translatable("ghostcoords.config.clear_data").withStyle(ChatFormatting.RED),
                                button -> {
                                    DeathTracker.clear();
                                    button.setMessage(Component.translatable("ghostcoords.config.cleared").withStyle(ChatFormatting.GREEN));
                                    button.active = false;
                                }
                        )
                        .bounds(centerX, y, buttonWidth, buttonHeight)
                        .build()
        );

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .bounds((this.width - 200) / 2, this.height - 32, 200, 20)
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
        GhostCoordsConfig.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
