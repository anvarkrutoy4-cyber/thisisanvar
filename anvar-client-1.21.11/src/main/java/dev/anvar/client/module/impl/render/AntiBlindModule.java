package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.entity.effect.StatusEffects;

public class AntiBlindModule extends Module {
    public AntiBlindModule() {
        super("AntiBlind", "Removes Blindness, Darkness, and Nausea screen effects", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        mc.player.removeStatusEffect(StatusEffects.BLINDNESS);
        mc.player.removeStatusEffect(StatusEffects.DARKNESS);
        mc.player.removeStatusEffect(StatusEffects.NAUSEA);
    }
}
