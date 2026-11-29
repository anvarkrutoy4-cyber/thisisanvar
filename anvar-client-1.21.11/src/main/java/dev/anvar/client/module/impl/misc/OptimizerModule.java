package dev.anvar.client.module.impl.misc;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.ModeSetting;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.particle.ParticlesMode;

public class OptimizerModule extends Module {
    public final ModeSetting preset = addSetting(new ModeSetting(
        "Preset",
        "Graphics & FPS optimization preset",
        "Balanced",
        "Potato", "MaxFPS", "Balanced", "Good", "Pretty", "Ultra"
    ));

    private String lastApplied = "";

    public OptimizerModule() {
        super("Optimizer", "One-click FPS & visual quality presets", Category.MISC);
    }

    @Override
    public void onEnable() {
        lastApplied = "";
        applyPreset();
    }

    @Override
    public void onTick() {
        if (!preset.getValue().equals(lastApplied)) {
            applyPreset();
        }
    }

    private void applyPreset() {
        if (mc.options == null) return;
        String p = preset.getValue();
        lastApplied = p;

        switch (p) {
            case "Potato" -> {
                mc.options.getViewDistance().setValue(4);
                mc.options.getSimulationDistance().setValue(4);
                mc.options.getEntityDistanceScaling().setValue(0.5);
                mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                mc.options.getEntityShadows().setValue(false);
                mc.options.getAo().setValue(false);
                mc.options.getEnableVsync().setValue(false);
            }
            case "MaxFPS" -> {
                mc.options.getViewDistance().setValue(6);
                mc.options.getSimulationDistance().setValue(5);
                mc.options.getEntityDistanceScaling().setValue(0.75);
                mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                mc.options.getEntityShadows().setValue(false);
                mc.options.getAo().setValue(true);
                mc.options.getEnableVsync().setValue(false);
            }
            case "Balanced" -> {
                mc.options.getViewDistance().setValue(10);
                mc.options.getSimulationDistance().setValue(8);
                mc.options.getEntityDistanceScaling().setValue(1.0);
                mc.options.getParticles().setValue(ParticlesMode.DECREASED);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
                mc.options.getEntityShadows().setValue(false);
                mc.options.getAo().setValue(true);
                mc.options.getEnableVsync().setValue(false);
            }
            case "Good" -> {
                mc.options.getViewDistance().setValue(12);
                mc.options.getSimulationDistance().setValue(10);
                mc.options.getEntityDistanceScaling().setValue(1.25);
                mc.options.getParticles().setValue(ParticlesMode.ALL);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
                mc.options.getEntityShadows().setValue(true);
                mc.options.getAo().setValue(true);
                mc.options.getEnableVsync().setValue(false);
            }
            case "Pretty" -> {
                mc.options.getViewDistance().setValue(16);
                mc.options.getSimulationDistance().setValue(12);
                mc.options.getEntityDistanceScaling().setValue(1.5);
                mc.options.getParticles().setValue(ParticlesMode.ALL);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
                mc.options.getEntityShadows().setValue(true);
                mc.options.getAo().setValue(true);
                mc.options.getEnableVsync().setValue(true);
            }
            case "Ultra" -> {
                mc.options.getViewDistance().setValue(24);
                mc.options.getSimulationDistance().setValue(16);
                mc.options.getEntityDistanceScaling().setValue(2.0);
                mc.options.getParticles().setValue(ParticlesMode.ALL);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
                mc.options.getEntityShadows().setValue(true);
                mc.options.getAo().setValue(true);
                mc.options.getEnableVsync().setValue(true);
            }
        }
    }

    @Override
    public String getDisplaySuffix() { return preset.getValue(); }
}
