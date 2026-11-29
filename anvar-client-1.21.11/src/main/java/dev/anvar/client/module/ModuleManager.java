package dev.anvar.client.module;

import dev.anvar.client.module.impl.combat.*;
import dev.anvar.client.module.impl.hud.*;
import dev.anvar.client.module.impl.misc.*;
import dev.anvar.client.module.impl.movement.*;
import dev.anvar.client.module.impl.player.*;
import dev.anvar.client.module.impl.render.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        // Combat (Singleplayer & HUD helpers)
        register(new KillAuraModule());
        register(new CrystalAuraModule());
        register(new AutoTrapModule());
        register(new SurroundModule());
        register(new SelfTrapModule());
        register(new AutoWebModule());
        register(new TriggerBotModule());
        register(new AimAssistModule());
        register(new BowAimModule());
        register(new AutoBowReleaseModule());
        register(new AutoTotemModule());
        register(new AutoGappleModule());
        register(new AutoShieldModule());
        register(new AutoWeaponModule());
        register(new CriticalsModule());
        register(new WTapModule());
        register(new JumpResetModule());
        register(new VelocityModule());
        register(new StrafeTargetModule());
        register(new TargetHUDModule());
        register(new ReachDisplayModule());
        register(new ComboCounterModule());
        register(new TotemCounterModule());
        register(new KillCounterModule());
        register(new AttackCooldownModule());
        register(new LowHealthAlertModule());
        register(new HitSoundModule());

        // Movement
        register(new ToggleSprintModule());
        register(new NoJumpDelayModule());
        register(new FlightModule());
        register(new SpeedModule());
        register(new SpiderModule());
        register(new ScaffoldModule());
        register(new JesusModule());
        register(new StepModule());
        register(new HighJumpModule());
        register(new AutoJumpOffModule());
        register(new AutoWalkModule());
        register(new AutoSneakModule());

        // Render / Visuals
        register(new FullbrightModule());
        register(new WaypointsModule());
        register(new ZoomModule());
        register(new CustomFOVModule());
        register(new NoHurtCamModule());
        register(new TimeChangerModule());
        register(new NoWeatherModule());
        register(new AntiBlindModule());
        register(new EntityGlowModule());
        register(new CrosshairPlusModule());

        // Player
        register(new AutoRespawnModule());
        register(new FastPlaceModule());
        register(new DeathCoordsModule());
        register(new NoFallModule());
        register(new AutoMineModule());
        register(new AutoEatModule());
        register(new AutoToolModule());
        register(new AntiAFKModule());

        // HUD
        register(new WatermarkModule());
        register(new ArrayListModule());
        register(new CoordsHUDModule());
        register(new KeystrokesModule());
        register(new ArmorHUDModule());
        register(new PotionHUDModule());
        register(new StatsHUDModule());
        register(new BiomeHUDModule());
        register(new ClockHUDModule());
        register(new HungerHUDModule());
        register(new EntityCountHUDModule());

        // Misc
        register(new ClickGuiModule());
        register(new OptimizerModule());
        register(new BetterChatModule());
        register(new FPSBoostModule());
        register(new RainbowThemeModule());
    }

    private void register(Module module) { modules.add(module); }
    public List<Module> getModules() { return modules; }

    public List<Module> getByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module module : modules) {
            if (clazz.isInstance(module)) return (T) module;
        }
        return null;
    }

    public void onTick() {
        for (Module module : modules) {
            if (module.isEnabled()) module.onTick();
        }
    }
}
