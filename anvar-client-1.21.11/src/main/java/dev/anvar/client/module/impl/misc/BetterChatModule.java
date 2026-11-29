package dev.anvar.client.module.impl.misc;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;

public class BetterChatModule extends Module {
    public final BooleanSetting timestamps = addSetting(new BooleanSetting("Timestamps", "Prefix incoming chat with [HH:mm]", true));

    public BetterChatModule() {
        super("BetterChat", "Enhances chat readability and formatting", Category.MISC);
    }
}
