package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class ZoomModule extends Module {
    public final NumberSetting zoomFov = addSetting(new NumberSetting("Zoom FOV", "Target field of view when zoomed", 30.0, 10.0, 60.0, 1.0));
    public final BooleanSetting smooth = addSetting(new BooleanSetting("Smooth", "Smoothly interpolate FOV transitions", true));
    public final BooleanSetting cinematic = addSetting(new BooleanSetting("Cinematic", "Enable smooth camera while zoomed", false));

    private float currentFactor = 1.0f;
    private boolean prevSmoothCamera = false;

    public ZoomModule() {
        super("Zoom", "OptiFine-style smooth camera zoom", Category.RENDER, GLFW.GLFW_KEY_C);
    }

    @Override
    public void onEnable() {
        if (mc.options != null && cinematic.isEnabled()) {
            prevSmoothCamera = mc.options.smoothCameraEnabled;
            mc.options.smoothCameraEnabled = true;
        }
    }

    @Override
    public void onDisable() {
        if (mc.options != null && cinematic.isEnabled()) {
            mc.options.smoothCameraEnabled = prevSmoothCamera;
        }
    }

    public float applyZoom(float originalFov) {
        float target = isEnabled() ? (float) (zoomFov.getValue() / Math.max(30.0f, originalFov)) : 1.0f;
        if (smooth.isEnabled()) {
            currentFactor += (target - currentFactor) * 0.18f;
        } else {
            currentFactor = target;
        }
        return originalFov * currentFactor;
    }

    @Override
    public String getDisplaySuffix() { return zoomFov.getInt() + "°"; }
}
