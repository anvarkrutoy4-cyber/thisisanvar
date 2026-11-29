package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class CriticalsModule extends Module {
    public CriticalsModule() {
        super("Criticals", "Small hop when attacking on ground (Singleplayer only)", Category.COMBAT);
    }

    public void onAttack() {
        if (mc.player == null || !mc.isInSingleplayer()) return;
        if (mc.player.isOnGround() && !mc.player.isTouchingWater()) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.12, mc.player.getVelocity().z);
        }
    }
}
