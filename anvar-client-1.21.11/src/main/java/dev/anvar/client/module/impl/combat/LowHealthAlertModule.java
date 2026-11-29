package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;

public class LowHealthAlertModule extends Module {
    public final NumberSetting threshold = addSetting(new NumberSetting("Hearts", "Trigger alert below this HP (half-hearts)", 8.0, 2.0, 18.0, 1.0));

    public LowHealthAlertModule() {
        super("LowHealth", "Pulses a subtle crimson edge warning when HP is low", Category.COMBAT);
        setEnabled(true);
    }
}
