package dev.anvar.client.gui;

import net.minecraft.client.gui.DrawContext;

public final class RenderUtils {
    private RenderUtils() {}

    public static int withAlpha(int argb, int alpha) {
        return ((alpha & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * t);
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int animatedGradient(int startColor, int endColor, int indexOffset) {
        double time = (System.currentTimeMillis() % 3200L) / 3200.0;
        double wave = 0.5 + 0.5 * Math.sin((time * Math.PI * 2.0) + indexOffset * 0.35);
        return lerpColor(startColor, endColor, (float) wave);
    }

    public static void drawRoundedRect(DrawContext ctx, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.min(radius, Math.min(width / 2, height / 2));
        if (r <= 0) {
            ctx.fill(x, y, x + width, y + height, color);
            return;
        }
        ctx.fill(x + r, y, x + width - r, y + height, color);
        ctx.fill(x, y + r, x + r, y + height - r, color);
        ctx.fill(x + width - r, y + r, x + width, y + height - r, color);

        for (int i = 0; i < r; i++) {
            int dy = r - i;
            int dx = (int) Math.floor(r - Math.sqrt((double) (r * r - dy * dy)));
            ctx.fill(x + dx, y + i, x + r, y + i + 1, color);
            ctx.fill(x + width - r, y + i, x + width - dx, y + i + 1, color);
            ctx.fill(x + dx, y + height - 1 - i, x + r, y + height - i, color);
            ctx.fill(x + width - r, y + height - 1 - i, x + width - dx, y + height - i, color);
        }
    }

    public static void drawSoftShadow(DrawContext ctx, int x, int y, int width, int height, int radius, int layers) {
        for (int i = layers; i >= 1; i--) {
            int alpha = Math.max(4, 24 - i * 4);
            drawRoundedRect(ctx, x - i, y - i + 1, width + i * 2, height + i * 2, radius + i, withAlpha(0x000000, alpha));
        }
    }

    public static void drawHorizontalGradient(DrawContext ctx, int x, int y, int width, int height, int startColor, int endColor) {
        if (width <= 0 || height <= 0) return;
        int segments = Math.max(1, Math.min(width, 48));
        float segW = (float) width / segments;
        for (int i = 0; i < segments; i++) {
            int sx = x + Math.round(i * segW);
            int ex = x + Math.round((i + 1) * segW);
            int c = lerpColor(startColor, endColor, (float) i / Math.max(1, segments - 1));
            ctx.fill(sx, y, ex, y + height, c);
        }
    }
}
