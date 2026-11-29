package dev.anvar.client.mixin;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.impl.movement.NoJumpDelayModule;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Shadow
    private int jumpingCooldown;

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void onTickMovement(CallbackInfo ci) {
        AnvarClient client = AnvarClient.getInstance();
        if (client == null) return;
        NoJumpDelayModule noJumpDelay = client.getModuleManager().getModule(NoJumpDelayModule.class);
        if (noJumpDelay != null && noJumpDelay.isEnabled()) {
            this.jumpingCooldown = 0;
        }
    }
}
