package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;

public class CrosshairPlusModule extends Module {
    public final NumberSetting size = addSetting(new NumberSetting("Size", "Crosshair arm length", 5.0, 2.0, 12.0, 1.0));
    public final NumberSetting gap = addSetting(new NumberSetting("Gap", "Center gap", 2.0, 0.0, 6.0, 1.0));

    public CrosshairPlusModule() {
        super("Crosshair+", "Draws a crisp custom-colored crosshair", Category.RENDER);
    }
}
