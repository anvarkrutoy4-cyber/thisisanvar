package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;

public class BiomeHUDModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 290, 0, 1080, 2));

    public BiomeHUDModule() {
        super("BiomeHUD", "Displays the current biome name", Category.HUD);
    }
}
