package dev.anvar.client.config;

import com.google.gson.*;
import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.module.ModuleManager;
import dev.anvar.client.setting.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;
    private final Map<Category, int[]> panelPositions = new EnumMap<>(Category.class);

    public ConfigManager() {
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve("anvar").resolve("config.json");
        initDefaultPanels();
    }

    public void initDefaultPanels() {
        int startX = 24;
        int idx = 0;
        for (Category cat : Category.values()) {
            panelPositions.put(cat, new int[]{startX + idx * 136, 48});
            idx++;
        }
    }

    public int[] getPanelPos(Category category) {
        return panelPositions.computeIfAbsent(category, c -> new int[]{24, 48});
    }

    public void setPanelPos(Category category, int x, int y) {
        panelPositions.put(category, new int[]{x, y});
    }

    public void save(ModuleManager moduleManager) {
        JsonObject root = new JsonObject();
        JsonObject modulesObj = new JsonObject();

        for (Module m : moduleManager.getModules()) {
            JsonObject mObj = new JsonObject();
            mObj.addProperty("enabled", m.isEnabled());
            mObj.addProperty("key", m.getKeyCode());

            JsonObject settingsObj = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                if (s instanceof BooleanSetting bs) settingsObj.addProperty(s.getName(), bs.getValue());
                else if (s instanceof NumberSetting ns) settingsObj.addProperty(s.getName(), ns.getValue());
                else if (s instanceof ModeSetting ms) settingsObj.addProperty(s.getName(), ms.getValue());
                else if (s instanceof ColorSetting cs) settingsObj.addProperty(s.getName(), cs.getValue());
            }
            mObj.add("settings", settingsObj);
            modulesObj.add(m.getName(), mObj);
        }
        root.add("modules", modulesObj);

        JsonObject panelsObj = new JsonObject();
        for (Map.Entry<Category, int[]> entry : panelPositions.entrySet()) {
            JsonObject p = new JsonObject();
            p.addProperty("x", entry.getValue()[0]);
            p.addProperty("y", entry.getValue()[1]);
            panelsObj.add(entry.getKey().name(), p);
        }
        root.add("panels", panelsObj);

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load(ModuleManager moduleManager) {
        if (!Files.exists(configPath)) return;
        try {
            String raw = Files.readString(configPath);
            JsonObject root = JsonParser.parseString(raw).getAsJsonObject();

            if (root.has("modules")) {
                JsonObject modulesObj = root.getAsJsonObject("modules");
                for (Module m : moduleManager.getModules()) {
                    if (!modulesObj.has(m.getName())) continue;
                    JsonObject mObj = modulesObj.getAsJsonObject(m.getName());
                    if (mObj.has("key")) m.setKeyCode(mObj.get("key").getAsInt());
                    if (mObj.has("settings")) {
                        JsonObject settingsObj = mObj.getAsJsonObject("settings");
                        for (Setting<?> s : m.getSettings()) {
                            if (!settingsObj.has(s.getName())) continue;
                            JsonElement el = settingsObj.get(s.getName());
                            if (s instanceof BooleanSetting bs) bs.setValue(el.getAsBoolean());
                            else if (s instanceof NumberSetting ns) ns.setValue(el.getAsDouble());
                            else if (s instanceof ModeSetting ms) ms.setValue(el.getAsString());
                            else if (s instanceof ColorSetting cs) cs.setValue(el.getAsInt());
                        }
                    }
                    if (mObj.has("enabled") && !m.getName().equals("ClickGUI")) {
                        m.setEnabled(mObj.get("enabled").getAsBoolean());
                    }
                }
            }

            if (root.has("panels")) {
                JsonObject panelsObj = root.getAsJsonObject("panels");
                for (Category cat : Category.values()) {
                    if (panelsObj.has(cat.name())) {
                        JsonObject p = panelsObj.getAsJsonObject(cat.name());
                        panelPositions.put(cat, new int[]{p.get("x").getAsInt(), p.get("y").getAsInt()});
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
