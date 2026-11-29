package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Items;

public class AutoShieldModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Block when mob is within blocks", 3.5, 2.0, 6.0, 0.5));

    private boolean blocking = false;

    public AutoShieldModule() {
        super("AutoShield", "Raises shield when hostile mobs get close (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        boolean hasShield = mc.player.getOffHandStack().isOf(Items.SHIELD) || mc.player.getMainHandStack().isOf(Items.SHIELD);
        if (!hasShield) {
            releaseShield();
            return;
        }

        boolean danger = false;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof HostileEntity mob && mob.isAlive() && mc.player.distanceTo(mob) <= range.getValue()) {
                danger = true;
                break;
            }
        }

        if (danger && !mc.options.attackKey.isPressed()) {
            mc.options.useKey.setPressed(true);
            blocking = true;
        } else {
            releaseShield();
        }
    }

    private void releaseShield() {
        if (blocking && mc.options != null) {
            mc.options.useKey.setPressed(false);
            blocking = false;
        }
    }

    @Override
    public void onDisable() {
        releaseShield();
    }
}
