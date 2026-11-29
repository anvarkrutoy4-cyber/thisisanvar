package dev.anvar.client.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class WaypointManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int[] COLORS = { 0xFF8B5CF6, 0xFF38BDF8, 0xFF10B981, 0xFFF59E0B, 0xFFF43F5E };
    private final Path path;
    private final List<Waypoint> waypoints = new ArrayList<>();

    public WaypointManager() {
        this.path = FabricLoader.getInstance().getConfigDir().resolve("anvar").resolve("waypoints.json");
        load();
    }

    public List<Waypoint> getWaypoints() { return waypoints; }

    public void add(String name, int x, int y, int z, String dimension) {
        int color = COLORS[waypoints.size() % COLORS.length];
        waypoints.add(new Waypoint(name, x, y, z, dimension, color));
        save();
    }

    public void remove(int index) {
        if (index >= 0 && index < waypoints.size()) {
            waypoints.remove(index);
            save();
        }
    }

    public void save() {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(waypoints));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!Files.exists(path)) return;
        try {
            String raw = Files.readString(path);
            Type type = new TypeToken<List<Waypoint>>() {}.getType();
            List<Waypoint> loaded = GSON.fromJson(raw, type);
            if (loaded != null) {
                waypoints.clear();
                waypoints.addAll(loaded);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
