package dev.anvar.client.mixin;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.ModuleManager;
import dev.anvar.client.module.impl.render.CustomFOVModule;
import dev.anvar.client.module.impl.render.NoHurtCamModule;
import dev.anvar.client.module.impl.render.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onTiltViewWhenHurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        AnvarClient client = AnvarClient.getInstance();
        if (client == null) return;
        NoHurtCamModule noHurtCam = client.getModuleManager().getModule(NoHurtCamModule.class);
        if (noHurtCam != null && noHurtCam.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        AnvarClient client = AnvarClient.getInstance();
        if (client == null) return;
        ModuleManager mm = client.getModuleManager();

        float fov = cir.getReturnValue();
        CustomFOVModule customFov = mm.getModule(CustomFOVModule.class);
        if (customFov != null && customFov.isEnabled()) {
            fov = customFov.fov.getFloat();
        }

        ZoomModule zoom = mm.getModule(ZoomModule.class);
        if (zoom != null) {
            fov = zoom.applyZoom(fov);
        }
        cir.setReturnValue(fov);
    }
}
