package com.ghostcoords.mixin;

import com.ghostcoords.data.DeathTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void onDeathScreenInit(Component causeOfDeath, boolean isHardcore, LocalPlayer player, CallbackInfo ci) {
        LocalPlayer targetPlayer = (player != null) ? player : Minecraft.getInstance().player;
        if (targetPlayer != null) {
            DeathTracker.recordDeath(targetPlayer, causeOfDeath);
        }
    }
}
