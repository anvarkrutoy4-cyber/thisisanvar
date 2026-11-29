package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;

public class HungerHUDModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 334, 0, 1080, 2));

    public HungerHUDModule() {
        super("HungerHUD", "Displays exact food and saturation levels", Category.HUD);
    }
}
