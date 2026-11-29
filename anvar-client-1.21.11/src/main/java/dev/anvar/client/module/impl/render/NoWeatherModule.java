package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class NoWeatherModule extends Module {
    public NoWeatherModule() {
        super("NoWeather", "Clears client-side rain and thunder", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.world != null) {
            mc.world.setRainGradient(0.0f);
            mc.world.setThunderGradient(0.0f);
        }
    }
}
