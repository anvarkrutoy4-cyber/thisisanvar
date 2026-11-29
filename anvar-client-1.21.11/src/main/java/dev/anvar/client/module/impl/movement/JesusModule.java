package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.util.math.Vec3d;

public class JesusModule extends Module {
    public JesusModule() {
        super("Jesus", "Walk across water surfaces (Singleplayer only)", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.isTouchingWater() && !mc.player.isSneaking()) {
            Vec3d vel = mc.player.getVelocity();
            mc.player.setVelocity(vel.x, 0.08, vel.z);
        }
    }
}
