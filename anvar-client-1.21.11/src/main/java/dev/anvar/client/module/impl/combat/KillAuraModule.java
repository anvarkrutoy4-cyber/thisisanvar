package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public class KillAuraModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Attack reach in blocks", 4.2, 2.5, 6.0, 0.1));
    public final BooleanSetting cooldown = addSetting(new BooleanSetting("1.9 Cooldown", "Wait for full attack charge", true));
    public final BooleanSetting mobs = addSetting(new BooleanSetting("Hostile Mobs", "Target hostile mobs", true));
    public final BooleanSetting animals = addSetting(new BooleanSetting("Animals", "Target passive animals", false));
    public final BooleanSetting players = addSetting(new BooleanSetting("Players", "Target players (singleplayer)", false));
    public final BooleanSetting rotate = addSetting(new BooleanSetting("Rotate", "Look at target when attacking", true));

    public KillAuraModule() {
        super("KillAura", "Automatically attacks nearby entities (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (cooldown.isEnabled() && mc.player.getAttackCooldownProgress(0.0f) < 0.95f) return;

        LivingEntity best = null;
        double bestDist = range.getValue();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || living == mc.player || !living.isAlive()) continue;
            if (!isValidTarget(living)) continue;
            double dist = mc.player.distanceTo(living);
            if (dist <= bestDist) {
                bestDist = dist;
                best = living;
            }
        }

        if (best != null) {
            if (rotate.isEnabled()) {
                faceEntity(best);
            }
            mc.interactionManager.attackEntity(mc.player, best);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private boolean isValidTarget(LivingEntity e) {
        if (e instanceof PlayerEntity) return players.isEnabled();
        if (e instanceof HostileEntity) return mobs.isEnabled();
        if (e instanceof AnimalEntity) return animals.isEnabled();
        return mobs.isEnabled();
    }

    private void faceEntity(Entity target) {
        if (mc.player == null) return;
        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getHeight() * 0.5) - mc.player.getEyeY();
        double dz = target.getZ() - mc.player.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }

    @Override
    public String getDisplaySuffix() {
        return String.format(java.util.Locale.ROOT, "%.1f", range.getValue());
    }
}
