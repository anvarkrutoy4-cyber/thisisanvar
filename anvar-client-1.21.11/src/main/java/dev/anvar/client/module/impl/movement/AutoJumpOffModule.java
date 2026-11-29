package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class AutoJumpOffModule extends Module {
    public AutoJumpOffModule() {
        super("AutoJumpOff", "Keeps vanilla Auto-Jump disabled", Category.MOVEMENT);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        if (mc.options != null && mc.options.getAutoJump().getValue()) {
            mc.options.getAutoJump().setValue(false);
        }
    }
}
