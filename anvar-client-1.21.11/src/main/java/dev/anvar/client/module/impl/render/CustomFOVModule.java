package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;

public class CustomFOVModule extends Module {
    public final NumberSetting fov = addSetting(new NumberSetting("FOV", "Custom base field of view", 105.0, 30.0, 140.0, 1.0));

    public CustomFOVModule() {
        super("CustomFOV", "Overrides the vanilla field of view limit", Category.RENDER);
    }

    @Override
    public String getDisplaySuffix() { return String.valueOf(fov.getInt()); }
}
