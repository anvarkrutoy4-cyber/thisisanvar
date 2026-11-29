package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.ModeSetting;

public class ArrayListModule extends Module {
    public final ModeSetting sortMode = addSetting(new ModeSetting("Sort", "Module sorting order", "Length", "Length", "Alphabetical"));
    public final BooleanSetting showSuffix = addSetting(new BooleanSetting("Suffixes", "Show mode/value tags", true));
    public final BooleanSetting hideHudModules = addSetting(new BooleanSetting("Hide HUD", "Omit HUD modules from the list", true));
    public final BooleanSetting accentBar = addSetting(new BooleanSetting("Accent Bar", "Draw glowing right-edge bar", true));

    public ArrayListModule() {
        super("ArrayList", "Displays active modules in the top-right corner", Category.HUD);
        setEnabled(true);
    }
}
