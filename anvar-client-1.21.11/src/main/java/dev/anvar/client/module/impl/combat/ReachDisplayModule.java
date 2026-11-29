package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;

public class ReachDisplayModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 172, 0, 1080, 2));

    private double lastReach = 0.0;
    private long lastHitTime = 0L;

    public ReachDisplayModule() {
        super("ReachDisplay", "Shows the exact distance in blocks of your last melee hit", Category.COMBAT);
    }

    public void onAttackEntity(Entity target) {
        if (mc.player == null || target == null) return;
        lastReach = mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
        lastHitTime = System.currentTimeMillis();
    }

    public double getLastReach() {
        if (System.currentTimeMillis() - lastHitTime > 4000L) return 0.0;
        return lastReach;
    }
}
