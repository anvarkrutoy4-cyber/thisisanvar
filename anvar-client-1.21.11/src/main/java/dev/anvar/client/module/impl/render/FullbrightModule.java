package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.ModeSetting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class FullbrightModule extends Module {
    public final ModeSetting mode = addSetting(new ModeSetting("Mode", "Fullbright method", "NightVision", "NightVision", "Gamma"));
    private double previousGamma = 1.0;

    public FullbrightModule() {
        super("Fullbright", "Brightens dark caves and night environments", Category.RENDER);
    }

    @Override
    public void onEnable() {
        if (mc.options != null) {
            previousGamma = mc.options.getGamma().getValue();
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mode.is("NightVision")) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        } else {
            mc.options.getGamma().setValue(16.0);
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null && mode.is("NightVision")) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        if (mc.options != null) {
            mc.options.getGamma().setValue(Math.min(1.0, Math.max(0.0, previousGamma)));
        }
    }

    @Override
    public String getDisplaySuffix() { return mode.getValue(); }
}
