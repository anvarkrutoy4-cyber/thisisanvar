package dev.anvar.client.module.impl.misc;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

import java.awt.Color;

public class RainbowThemeModule extends Module {
    public RainbowThemeModule() {
        super("RainbowUI", "Smoothly cycles GUI & HUD accents through the rainbow", Category.MISC);
    }

    @Override
    public void onTick() {
        ClickGuiModule gui = AnvarClient.getInstance().getModuleManager().getModule(ClickGuiModule.class);
        if (gui == null) return;
        float hue1 = (System.currentTimeMillis() % 4000L) / 4000.0f;
        float hue2 = (hue1 + 0.18f) % 1.0f;
        gui.theme.setValue("Custom");
        gui.primaryColor.setValue(0xFF000000 | (Color.HSBtoRGB(hue1, 0.78f, 0.98f) & 0x00FFFFFF));
        gui.secondaryColor.setValue(0xFF000000 | (Color.HSBtoRGB(hue2, 0.78f, 0.98f) & 0x00FFFFFF));
    }
}
