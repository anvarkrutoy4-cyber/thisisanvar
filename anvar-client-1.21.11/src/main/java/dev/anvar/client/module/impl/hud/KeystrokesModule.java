package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.NumberSetting;

public class KeystrokesModule extends Module {
    public final BooleanSetting showMouse = addSetting(new BooleanSetting("Mouse Buttons", "Show LMB/RMB and CPS", true));
    public final BooleanSetting showSpace = addSetting(new BooleanSetting("Spacebar", "Show jump key bar", true));
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 84, 0, 1080, 2));

    public KeystrokesModule() {
        super("Keystrokes", "Displays WASD, mouse clicks, and CPS on screen", Category.HUD);
    }
}
