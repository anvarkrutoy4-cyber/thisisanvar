package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class AutoMineModule extends Module {
    public AutoMineModule() {
        super("AutoMine", "Holds left-click for hands-free cobblestone/block mining", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.options != null && mc.currentScreen == null) {
            mc.options.attackKey.setPressed(true);
        }
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.attackKey.setPressed(false);
        }
    }
}
