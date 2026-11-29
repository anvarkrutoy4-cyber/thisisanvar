package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.MathHelper;

public class AimAssistModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Max target distance", 4.5, 2.5, 7.0, 0.5));
    public final NumberSetting speed = addSetting(new NumberSetting("Smooth", "Aim rotation speed", 0.25, 0.05, 1.0, 0.05));
    public final BooleanSetting clickOnly = addSetting(new BooleanSetting("Click Only", "Only assist while holding attack", true));

    public AimAssistModule() {
        super("AimAssist", "Smoothly guides aim toward nearby mobs (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (clickOnly.isEnabled() && !mc.options.attackKey.isPressed()) return;

        LivingEntity nearest = null;
        double bestDist = range.getValue();
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof HostileEntity living && living.isAlive()) {
                double d = mc.player.distanceTo(living);
                if (d <= bestDist) {
                    bestDist = d;
                    nearest = living;
                }
            }
        }
        if (nearest == null) return;

        double dx = nearest.getX() - mc.player.getX();
        double dy = (nearest.getY() + nearest.getHeight() * 0.5) - mc.player.getEyeY();
        double dz = nearest.getZ() - mc.player.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));

        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        float pitchDiff = targetPitch - mc.player.getPitch();

        float s = speed.getFloat();
        mc.player.setYaw(mc.player.getYaw() + yawDiff * s);
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + pitchDiff * s, -90.0f, 90.0f));
    }
}
