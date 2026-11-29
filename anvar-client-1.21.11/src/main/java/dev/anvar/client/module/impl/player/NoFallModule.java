package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class NoFallModule extends Module {
    public NoFallModule() {
        super("NoFall", "Softens fall velocity near ground (Singleplayer only)", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.fallDistance > 2.5f && mc.player.getVelocity().y < -0.5) {
            mc.player.setVelocity(mc.player.getVelocity().x, -0.08, mc.player.getVelocity().z);
            mc.player.fallDistance = 0.0f;
        }
    }
}
