package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class AutoWalkModule extends Module {
    public AutoWalkModule() {
        super("AutoWalk", "Automatically holds forward to walk hands-free", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.options != null) {
            mc.options.forwardKey.setPressed(true);
        }
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.forwardKey.setPressed(false);
        }
    }
}
