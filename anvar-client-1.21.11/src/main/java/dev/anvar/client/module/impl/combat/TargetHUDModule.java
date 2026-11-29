package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TargetHUDModule extends Module {
    public final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players Only", "Only show TargetHUD for players", false));
    public final BooleanSetting showDistance = addSetting(new BooleanSetting("Show Distance", "Display distance in blocks", true));
    public final NumberSetting holdSeconds = addSetting(new NumberSetting("Hold Time", "Seconds to keep TargetHUD visible", 3.0, 1.0, 8.0, 0.5));
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 360, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 280, 0, 1080, 2));

    private LivingEntity currentTarget = null;
    private long lastTargetTime = 0L;
    private float animatedHealth = 0.0f;

    public TargetHUDModule() {
        super("TargetHUD", "Displays a sleek card with target health and distance", Category.COMBAT);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        Entity hit = mc.targetedEntity;
        if (hit instanceof LivingEntity living && living.isAlive()) {
            if (!playersOnly.isEnabled() || living instanceof PlayerEntity) {
                currentTarget = living;
                lastTargetTime = System.currentTimeMillis();
            }
        }
        if (currentTarget != null) {
            if (!currentTarget.isAlive() || currentTarget.isRemoved() ||
                System.currentTimeMillis() - lastTargetTime > (long) (holdSeconds.getValue() * 1000.0)) {
                currentTarget = null;
            }
        }
    }

    public void onAttackEntity(Entity target) {
        if (target instanceof LivingEntity living && living.isAlive()) {
            if (!playersOnly.isEnabled() || living instanceof PlayerEntity) {
                currentTarget = living;
                lastTargetTime = System.currentTimeMillis();
            }
        }
    }

    public LivingEntity getCurrentTarget() { return currentTarget; }

    public float updateAnimatedHealth(float actualHealth) {
        if (animatedHealth <= 0.0f) animatedHealth = actualHealth;
        animatedHealth += (actualHealth - animatedHealth) * 0.15f;
        return animatedHealth;
    }
}
