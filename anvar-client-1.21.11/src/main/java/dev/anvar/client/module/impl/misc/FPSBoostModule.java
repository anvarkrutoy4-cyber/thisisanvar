package dev.anvar.client.module.impl.misc;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.particle.ParticlesMode;

public class FPSBoostModule extends Module {
    private ParticlesMode prevParticles = ParticlesMode.ALL;

    public FPSBoostModule() {
        super("FPSBoost", "Sets particles to minimal for higher frame rates", Category.MISC);
    }

    @Override
    public void onEnable() {
        if (mc.options != null) {
            prevParticles = mc.options.getParticles().getValue();
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
        }
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.getParticles().setValue(prevParticles);
        }
    }
}
