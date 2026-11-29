package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.NumberSetting;

public class CoordsHUDModule extends Module {
    public final BooleanSetting showNether = addSetting(new BooleanSetting("Nether Coords", "Show converted Overworld/Nether coordinates", true));
    public final BooleanSetting showDirection = addSetting(new BooleanSetting("Direction", "Show cardinal facing direction", true));
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal HUD offset", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical HUD offset", 36, 0, 1080, 2));

    public CoordsHUDModule() {
        super("CoordsHUD", "Displays player coordinates and facing direction", Category.HUD);
        setEnabled(true);
    }
}
