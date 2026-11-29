# Anvar Client (Minecraft 1.21.11 Fabric)

A sleek, Nursultan-inspired Fabric 1.21.11 utility client with a dark glassmorphic ClickGUI, combat HUD helpers, visual enhancements, and quality-of-life modules.

## Modules (24 Included)

### Combat Helpers
- **TargetHUD**: Sleek card showing target name, animated health bar, HP, and distance
- **ReachDisplay**: Shows exact hit distance (in blocks) of your last melee attack
- **ComboCounter**: Tracks consecutive PvP hit combos
- **TotemCounter**: Counts Totems of Undying across your inventory & offhand
- **AttackBar**: Crisp attack cooldown progress bar below the crosshair
- **LowHealth**: Pulsing crimson screen-edge alert when HP drops below threshold

### Render & Visuals
- **Fullbright** (`NightVision` / `Gamma`), **Zoom** (`C` key), **CustomFOV**, **NoHurtCam**, **TimeChanger**, **NoWeather**, **AntiBlind**

### HUD
- **Watermark**, **ArrayList**, **CoordsHUD**, **Keystrokes** (with CPS), **ArmorHUD**, **PotionHUD**

### Movement, Player & Misc
- **ToggleSprint**, **NoJumpDelay**, **AutoRespawn**, **FastPlace**, **DeathCoords**, **ClickGUI** (`Right Shift`), **BetterChat**, **FPSBoost**

## Build & Install

1. Extract `anvar-client-1.21.11/` and run `./gradlew build` (or `gradlew.bat build` on Windows) with **Java 21**.
2. Copy `build/libs/anvar-client-1.0.0.jar` into `.minecraft/mods/` alongside **Fabric Loader 0.18.1+** and **Fabric API 0.141.6+1.21.11**.
3. Press **Right Shift** in-game to open the Anvar Client ClickGUI.
