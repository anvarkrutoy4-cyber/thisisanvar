package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class BowAimModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Max bow target range", 24.0, 8.0, 48.0, 2.0));

    public BowAimModule() {
        super("BowAim", "Aims bow with gravity compensation toward mobs (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (!mc.player.isUsingItem() || !mc.player.getActiveItem().isOf(Items.BOW)) return;

        LivingEntity nearest = null;
        double best = range.getValue();
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof HostileEntity mob && mob.isAlive()) {
                double d = mc.player.distanceTo(mob);
                if (d <= best) {
                    best = d;
                    nearest = mob;
                }
            }
        }
        if (nearest == null) return;

        double dx = nearest.getX() - mc.player.getX();
        double dz = nearest.getZ() - mc.player.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        double dy = (nearest.getY() + nearest.getHeight() * 0.5) - mc.player.getEyeY() + (horiz * 0.06);

        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
        mc.player.setYaw(yaw);
        mc.player.setPitch(MathHelper.clamp(pitch, -90.0f, 90.0f));
    }
}
