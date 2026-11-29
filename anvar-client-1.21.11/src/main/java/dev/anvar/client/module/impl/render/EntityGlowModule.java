package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class EntityGlowModule extends Module {
    public EntityGlowModule() {
        super("EntityGlow", "Highlights nearby entities with a glow outline (Singleplayer only)", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.world == null || mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity && e != mc.player) {
                e.setGlowing(true);
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity && e != mc.player) {
                e.setGlowing(false);
            }
        }
    }
}
