package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class AutoSneakModule extends Module {
    public AutoSneakModule() {
        super("AutoSneak", "Keeps sneak held down automatically", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.options != null) {
            mc.options.sneakKey.setPressed(true);
        }
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.sneakKey.setPressed(false);
        }
    }
}
