package dev.anvar.client.module.impl.render;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;

public class WaypointsModule extends Module {
    public WaypointsModule() {
        super("Waypoints", "Shows saved waypoints from anywhere (Press B to open)", Category.RENDER);
        setEnabled(true);
    }
}
