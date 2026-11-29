package dev.anvar.client.module.impl.misc;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.ColorSetting;
import dev.anvar.client.setting.ModeSetting;
import org.lwjgl.glfw.GLFW;

public class ClickGuiModule extends Module {
    public final ModeSetting theme = addSetting(new ModeSetting("Theme", "Client color preset", "Anvar", "Anvar", "Cyber", "Crimson", "Emerald", "Custom"));
    public final ColorSetting primaryColor = addSetting(new ColorSetting("Primary", "Primary accent color", 0xFF8B5CF6));
    public final ColorSetting secondaryColor = addSetting(new ColorSetting("Secondary", "Secondary gradient color", 0xFF38BDF8));
    public final BooleanSetting darkBackdrop = addSetting(new BooleanSetting("Darken Screen", "Dim background when GUI is open", true));
    public final BooleanSetting animations = addSetting(new BooleanSetting("Animations", "Smooth panel & toggle animations", true));

    public ClickGuiModule() {
        super("ClickGUI", "Opens the Anvar Client module configuration screen", Category.MISC, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @Override
    public void onEnable() {
        if (mc.currentScreen == null) {
            mc.setScreen(AnvarClient.getInstance().getClickGuiScreen());
        }
        setEnabled(false);
    }

    public int getAccentStart() {
        return switch (theme.getValue()) {
            case "Cyber" -> 0xFF06B6D4;
            case "Crimson" -> 0xFFF43F5E;
            case "Emerald" -> 0xFF10B981;
            case "Custom" -> primaryColor.getValue();
            default -> 0xFF8B5CF6;
        };
    }

    public int getAccentEnd() {
        return switch (theme.getValue()) {
            case "Cyber" -> 0xFF3B82F6;
            case "Crimson" -> 0xFFFB923C;
            case "Emerald" -> 0xFF14B8A6;
            case "Custom" -> secondaryColor.getValue();
            default -> 0xFF38BDF8;
        };
    }
}
