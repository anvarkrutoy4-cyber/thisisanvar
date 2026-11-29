package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class KillCounterModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 238, 0, 1080, 2));

    private int kills = 0;
    private LivingEntity lastAttacked = null;

    public KillCounterModule() {
        super("KillCounter", "Counts enemies defeated during your session", Category.COMBAT);
    }

    public void onAttackEntity(Entity target) {
        if (target instanceof LivingEntity living) {
            lastAttacked = living;
        }
    }

    @Override
    public void onTick() {
        if (lastAttacked != null && (!lastAttacked.isAlive() || lastAttacked.getHealth() <= 0.0f)) {
            kills++;
            lastAttacked = null;
        }
    }

    public int getKills() { return kills; }
}
