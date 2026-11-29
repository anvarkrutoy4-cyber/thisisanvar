package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;

public class ArmorHUDModule extends Module {
    public final BooleanSetting showPercentage = addSetting(new BooleanSetting("Durability %", "Show durability percentage", true));

    public ArmorHUDModule() {
        super("ArmorHUD", "Displays equipped armor and durability above the hotbar", Category.HUD);
        setEnabled(true);
    }
}
