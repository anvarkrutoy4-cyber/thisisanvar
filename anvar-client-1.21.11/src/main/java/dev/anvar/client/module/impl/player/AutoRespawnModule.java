package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawnModule extends Module {
    public AutoRespawnModule() {
        super("AutoRespawn", "Automatically respawns when the death screen appears", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.currentScreen instanceof DeathScreen) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
    }
}
