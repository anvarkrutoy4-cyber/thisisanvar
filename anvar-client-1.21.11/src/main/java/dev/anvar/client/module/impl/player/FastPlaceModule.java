package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;

public class FastPlaceModule extends Module {
    public final NumberSetting delay = addSetting(new NumberSetting("Delay", "Right-click use cooldown ticks", 1.0, 0.0, 4.0, 1.0));

    public FastPlaceModule() {
        super("FastPlace", "Reduces right-click block/item use delay", Category.PLAYER);
    }

    @Override
    public String getDisplaySuffix() { return String.valueOf(delay.getInt()); }
}
