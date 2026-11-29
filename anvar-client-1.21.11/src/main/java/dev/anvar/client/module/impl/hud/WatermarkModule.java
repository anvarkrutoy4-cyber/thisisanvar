package dev.anvar.client.module.impl.hud;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;
import dev.anvar.client.setting.ModeSetting;

public class WatermarkModule extends Module {
    public final ModeSetting style = addSetting(new ModeSetting("Style", "Watermark visual style", "Anvar", "Anvar", "Minimal", "Gradient"));
    public final BooleanSetting showFps = addSetting(new BooleanSetting("Show FPS", "Display current FPS", true));
    public final BooleanSetting showPing = addSetting(new BooleanSetting("Show Ping", "Display server latency", true));
    public final BooleanSetting showServer = addSetting(new BooleanSetting("Show Server", "Display server address or Singleplayer", true));

    public WatermarkModule() {
        super("Watermark", "Displays the Anvar Client watermark pill", Category.HUD);
        setEnabled(true);
    }

    @Override
    public String getDisplaySuffix() { return style.getValue(); }
}
