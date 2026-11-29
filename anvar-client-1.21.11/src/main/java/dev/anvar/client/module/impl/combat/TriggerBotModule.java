package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public class TriggerBotModule extends Module {
    public final BooleanSetting cooldown = addSetting(new BooleanSetting("1.9 Cooldown", "Wait for full attack charge", true));
    public final BooleanSetting ignorePlayers = addSetting(new BooleanSetting("Ignore Players", "Skip player entities", true));

    public TriggerBotModule() {
        super("TriggerBot", "Attacks the entity under your crosshair (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (cooldown.isEnabled() && mc.player.getAttackCooldownProgress(0.0f) < 0.95f) return;

        Entity target = mc.targetedEntity;
        if (target instanceof LivingEntity living && living.isAlive()) {
            if (ignorePlayers.isEnabled() && living instanceof PlayerEntity) return;
            mc.interactionManager.attackEntity(mc.player, living);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
