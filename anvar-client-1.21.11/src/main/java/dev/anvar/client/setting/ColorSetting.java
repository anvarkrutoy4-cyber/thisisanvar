package dev.anvar.client.setting;

public class ColorSetting extends Setting<Integer> {
    public static final int[] PRESETS = {
        0xFF8B5CF6, // Violet
        0xFF38BDF8, // Cyan
        0xFFF43F5E, // Crimson
        0xFF10B981, // Emerald
        0xFFF59E0B, // Amber
        0xFFEC4899  // Neon Pink
    };

    public ColorSetting(String name, String description, int defaultArgb) {
        super(name, description, defaultArgb);
    }

    public void cyclePreset() {
        int current = getValue();
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i] == current) {
                setValue(PRESETS[(i + 1) % PRESETS.length]);
                return;
            }
        }
        setValue(PRESETS[0]);
    }
}
