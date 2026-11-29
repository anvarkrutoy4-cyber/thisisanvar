package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.ModeSetting;

public class TimeChangerModule extends Module {
    public final ModeSetting preset = addSetting(new ModeSetting("Time", "Client-side sky time", "Sunset", "Day", "Sunset", "Night", "Midnight"));

    public TimeChangerModule() {
        super("TimeChanger", "Changes the client-side sky time of day", Category.RENDER);
    }

    public long getTargetTime() {
        return switch (preset.getValue()) {
            case "Day" -> 6000L;
            case "Sunset" -> 12500L;
            case "Night" -> 15000L;
            case "Midnight" -> 18000L;
            default -> 6000L;
        };
    }

    @Override
    public String getDisplaySuffix() { return preset.getValue(); }
}
