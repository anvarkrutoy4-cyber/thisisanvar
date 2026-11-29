package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.util.math.Vec3d;

public class StepModule extends Module {
    public StepModule() {
        super("Step", "Smoothly boosts up 1-block ledges (Singleplayer only)", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.horizontalCollision && mc.player.isOnGround()) {
            Vec3d vel = mc.player.getVelocity();
            mc.player.setVelocity(vel.x, 0.42, vel.z);
        }
    }
}
