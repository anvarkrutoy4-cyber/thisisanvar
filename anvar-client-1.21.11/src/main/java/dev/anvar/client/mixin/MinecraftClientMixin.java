package dev.anvar.client.mixin;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.impl.player.FastPlaceModule;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow
    private int itemUseCooldown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        AnvarClient client = AnvarClient.getInstance();
        if (client == null) return;
        FastPlaceModule fastPlace = client.getModuleManager().getModule(FastPlaceModule.class);
        if (fastPlace != null && fastPlace.isEnabled() && this.itemUseCooldown > fastPlace.delay.getInt()) {
            this.itemUseCooldown = fastPlace.delay.getInt();
        }
    }
}
