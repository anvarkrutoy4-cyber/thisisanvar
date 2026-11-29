package dev.anvar.client;

import dev.anvar.client.config.ConfigManager;
import dev.anvar.client.gui.ClickGuiScreen;
import dev.anvar.client.gui.HudRenderer;
import dev.anvar.client.gui.WaypointsScreen;
import dev.anvar.client.module.Module;
import dev.anvar.client.module.ModuleManager;
import dev.anvar.client.module.impl.combat.AutoWeaponModule;
import dev.anvar.client.module.impl.combat.ComboCounterModule;
import dev.anvar.client.module.impl.combat.CriticalsModule;
import dev.anvar.client.module.impl.combat.HitSoundModule;
import dev.anvar.client.module.impl.combat.KillCounterModule;
import dev.anvar.client.module.impl.combat.ReachDisplayModule;
import dev.anvar.client.module.impl.combat.TargetHUDModule;
import dev.anvar.client.module.impl.combat.WTapModule;
import dev.anvar.client.module.impl.render.TimeChangerModule;
import dev.anvar.client.waypoint.WaypointManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class AnvarClient implements ClientModInitializer {
    public static final String MOD_ID = "anvar";
    private static AnvarClient instance;

    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private WaypointManager waypointManager;
    private HudRenderer hudRenderer;
    private ClickGuiScreen clickGuiScreen;
    private WaypointsScreen waypointsScreen;
    private KeyBinding clickGuiKey;
    private KeyBinding waypointsKey;
    private final Map<Integer, Boolean> previousKeyStates = new HashMap<>();

    @Override
    public void onInitializeClient() {
        instance = this;

        this.moduleManager = new ModuleManager();
        this.moduleManager.init();

        this.configManager = new ConfigManager();
        this.configManager.load(this.moduleManager);

        this.waypointManager = new WaypointManager();
        this.hudRenderer = new HudRenderer();
        this.clickGuiScreen = new ClickGuiScreen();
        this.waypointsScreen = new WaypointsScreen();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));
        this.clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.anvar.clickgui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            category
        ));
        this.waypointsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.anvar.waypoints",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            category
        ));

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), (context, tickCounter) ->
            hudRenderer.render(context, tickCounter)
        );

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                AutoWeaponModule autoWeapon = moduleManager.getModule(AutoWeaponModule.class);
                if (autoWeapon != null && autoWeapon.isEnabled()) autoWeapon.onAttack();

                TargetHUDModule targetHud = moduleManager.getModule(TargetHUDModule.class);
                if (targetHud != null && targetHud.isEnabled()) targetHud.onAttackEntity(entity);

                ReachDisplayModule reach = moduleManager.getModule(ReachDisplayModule.class);
                if (reach != null && reach.isEnabled()) reach.onAttackEntity(entity);

                ComboCounterModule combo = moduleManager.getModule(ComboCounterModule.class);
                if (combo != null && combo.isEnabled()) combo.onAttackEntity(entity);

                CriticalsModule crits = moduleManager.getModule(CriticalsModule.class);
                if (crits != null && crits.isEnabled()) crits.onAttack();

                WTapModule wtap = moduleManager.getModule(WTapModule.class);
                if (wtap != null && wtap.isEnabled()) wtap.onAttack();

                KillCounterModule kc = moduleManager.getModule(KillCounterModule.class);
                if (kc != null && kc.isEnabled()) kc.onAttackEntity(entity);

                HitSoundModule hitSound = moduleManager.getModule(HitSoundModule.class);
                if (hitSound != null && hitSound.isEnabled()) hitSound.onAttack();
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (clickGuiKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(clickGuiScreen);
            }
            if (waypointsKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(waypointsScreen);
            }

            handleModuleKeybinds(client);
            moduleManager.onTick();

            TimeChangerModule timeChanger = moduleManager.getModule(TimeChangerModule.class);
            if (timeChanger != null && timeChanger.isEnabled() && client.world != null) {
                client.world.setTime(
                    client.world.getTime(),
                    timeChanger.getTargetTime(),
                    false
                );
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            configManager.save(moduleManager);
            waypointManager.save();
        });
    }

    private void handleModuleKeybinds(MinecraftClient client) {
        if (client.currentScreen != null || client.getWindow() == null) return;
        for (Module module : moduleManager.getModules()) {
            int key = module.getKeyCode();
            if (key == GLFW.GLFW_KEY_UNKNOWN) continue;
            boolean down = InputUtil.isKeyPressed(client.getWindow(), key);
            boolean wasDown = previousKeyStates.getOrDefault(key, false);
            if (down && !wasDown) {
                module.toggle();
            }
            previousKeyStates.put(key, down);
        }
    }

    public static AnvarClient getInstance() { return instance; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public WaypointManager getWaypointManager() { return waypointManager; }
    public ClickGuiScreen getClickGuiScreen() { return clickGuiScreen; }
    public WaypointsScreen getWaypointsScreen() { return waypointsScreen; }
}
