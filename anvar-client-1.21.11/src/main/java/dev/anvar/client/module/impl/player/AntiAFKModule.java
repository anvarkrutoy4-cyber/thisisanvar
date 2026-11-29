package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class AntiAFKModule extends Module {
    private int timer = 0;

    public AntiAFKModule() {
        super("AntiAFK", "Performs a small idle jump periodically (Singleplayer only)", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        timer++;
        if (timer >= 100 && mc.player.isOnGround()) {
            mc.player.jump();
            timer = 0;
        }
    }
}
