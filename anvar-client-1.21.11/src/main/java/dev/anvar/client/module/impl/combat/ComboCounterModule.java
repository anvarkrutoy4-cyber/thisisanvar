package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;

public class ComboCounterModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 194, 0, 1080, 2));

    private int combo = 0;
    private int lastTargetId = -1;
    private int lastHurtTime = 0;
    private long lastHitTime = 0L;

    public ComboCounterModule() {
        super("ComboCounter", "Tracks your consecutive PvP hit combo streak", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.hurtTime > lastHurtTime && mc.player.hurtTime > 0) {
            combo = 0;
        }
        lastHurtTime = mc.player.hurtTime;

        if (combo > 0 && System.currentTimeMillis() - lastHitTime > 4500L) {
            combo = 0;
        }
    }

    public void onAttackEntity(Entity target) {
        if (target == null) return;
        if (target.getId() != lastTargetId) {
            combo = 1;
            lastTargetId = target.getId();
        } else {
            combo++;
        }
        lastHitTime = System.currentTimeMillis();
    }

    public int getCombo() { return combo; }
}
