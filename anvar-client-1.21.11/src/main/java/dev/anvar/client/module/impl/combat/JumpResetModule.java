package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class JumpResetModule extends Module {
    private int lastHurtTime = 0;

    public JumpResetModule() {
        super("JumpReset", "Jumps on hit to reduce knockback (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.hurtTime > lastHurtTime && mc.player.hurtTime > 0 && mc.player.isOnGround()) {
            mc.player.jump();
        }
        lastHurtTime = mc.player.hurtTime;
    }
}
