package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class WTapModule extends Module {
    private int resetTicks = 0;

    public WTapModule() {
        super("WTap", "Resets sprint on attack for extra knockback (Singleplayer only)", Category.COMBAT);
    }

    public void onAttack() {
        if (mc.player == null || !mc.isInSingleplayer()) return;
        if (mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            resetTicks = 2;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || !mc.isInSingleplayer()) return;
        if (resetTicks > 0) {
            resetTicks--;
            if (resetTicks == 0 && mc.options != null && mc.options.forwardKey.isPressed()) {
                mc.player.setSprinting(true);
            }
        }
    }
}
