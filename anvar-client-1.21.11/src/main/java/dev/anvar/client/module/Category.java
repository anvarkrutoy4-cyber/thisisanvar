package dev.anvar.client.module;

public enum Category {
    COMBAT("Combat", "⚔", 0xFFF43F5E),
    MOVEMENT("Movement", "⚡", 0xFF38BDF8),
    RENDER("Render", "◉", 0xFF8B5CF6),
    PLAYER("Player", "★", 0xFF10B981),
    HUD("HUD", "▣", 0xFFF59E0B),
    MISC("Misc", "⚙", 0xFFEC4899);

    private final String label;
    private final String icon;
    private final int accentColor;

    Category(String label, String icon, int accentColor) {
        this.label = label;
        this.icon = icon;
        this.accentColor = accentColor;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
    public int getAccentColor() { return accentColor; }
}
