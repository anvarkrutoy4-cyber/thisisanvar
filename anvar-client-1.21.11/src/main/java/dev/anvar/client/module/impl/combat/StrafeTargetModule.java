package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.Vec3d;

public class StrafeTargetModule extends Module {
    public StrafeTargetModule() {
        super("TargetStrafe", "Circles around the nearest mob while moving (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (!mc.options.forwardKey.isPressed()) return;

        LivingEntity nearest = null;
        double best = 5.0;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof HostileEntity mob && mob.isAlive()) {
                double d = mc.player.distanceTo(mob);
                if (d < best) {
                    best = d;
                    nearest = mob;
                }
            }
        }
        if (nearest == null) return;

        double dx = nearest.getX() - mc.player.getX();
        double dz = nearest.getZ() - mc.player.getZ();
        double angle = Math.atan2(dz, dx) + Math.PI / 2.0;
        double speed = 0.24;
        Vec3d vel = mc.player.getVelocity();
        mc.player.setVelocity(Math.cos(angle) * speed, vel.y, Math.sin(angle) * speed);
    }
}
