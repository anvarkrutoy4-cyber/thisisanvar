package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.Hand;

public class CrystalAuraModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Crystal break range", 4.5, 2.0, 6.0, 0.1));
    public final NumberSetting delayTicks = addSetting(new NumberSetting("Delay", "Ticks between crystal breaks", 2.0, 0.0, 10.0, 1.0));

    private int tickTimer = 0;

    public CrystalAuraModule() {
        super("CrystalAura", "Automatically detonates nearby End Crystals (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (tickTimer > 0) {
            tickTimer--;
            return;
        }

        EndCrystalEntity nearest = null;
        double bestDist = range.getValue();
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity crystal && crystal.isAlive()) {
                double dist = mc.player.distanceTo(crystal);
                if (dist <= bestDist) {
                    bestDist = dist;
                    nearest = crystal;
                }
            }
        }

        if (nearest != null) {
            mc.interactionManager.attackEntity(mc.player, nearest);
            mc.player.swingHand(Hand.MAIN_HAND);
            tickTimer = delayTicks.getInt();
        }
    }

    @Override
    public String getDisplaySuffix() {
        return String.format(java.util.Locale.ROOT, "%.1f", range.getValue());
    }
}
