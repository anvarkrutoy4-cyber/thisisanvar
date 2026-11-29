package dev.anvar.client.gui;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.impl.misc.ClickGuiModule;
import dev.anvar.client.waypoint.Waypoint;
import dev.anvar.client.waypoint.WaypointManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class WaypointsScreen extends Screen {
    private static final int WIN_W = 340;
    private static final int WIN_H = 260;
    private String newName = "";
    private boolean inputFocused = true;

    public WaypointsScreen() {
        super(Text.literal("Anvar Waypoints"));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x8807080F);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        if (tr == null) return;

        ClickGuiModule guiMod = AnvarClient.getInstance().getModuleManager().getModule(ClickGuiModule.class);
        int c1 = guiMod != null ? guiMod.getAccentStart() : 0xFF8B5CF6;
        int c2 = guiMod != null ? guiMod.getAccentEnd() : 0xFF38BDF8;

        int wx = (this.width - WIN_W) / 2;
        int wy = (this.height - WIN_H) / 2;

        RenderUtils.drawSoftShadow(ctx, wx, wy, WIN_W, WIN_H, 10, 6);
        RenderUtils.drawRoundedRect(ctx, wx, wy, WIN_W, WIN_H, 10, 0xF210121B);
        RenderUtils.drawHorizontalGradient(ctx, wx + 12, wy, WIN_W - 24, 2, c1, c2);

        ctx.drawText(tr, "ANVAR WAYPOINTS", wx + 14, wy + 12, 0xFFFFFFFF, true);

        // Input box + Add Here button
        int inputW = WIN_W - 108;
        int inputX = wx + 14;
        int inputY = wy + 30;
        RenderUtils.drawRoundedRect(ctx, inputX, inputY, inputW, 20, 5, 0xFF181C2B);
        if (inputFocused) RenderUtils.drawHorizontalGradient(ctx, inputX + 4, inputY + 18, inputW - 8, 2, c1, c2);
        String txt = newName.isEmpty() ? "Waypoint name..." : newName + ((System.currentTimeMillis() / 500) % 2 == 0 && inputFocused ? "_" : "");
        ctx.drawText(tr, txt, inputX + 7, inputY + 6, newName.isEmpty() ? 0xFF6B7280 : 0xFFF3F4F6, true);

        int addX = inputX + inputW + 6;
        boolean addHover = isInside(mouseX, mouseY, addX, inputY, 74, 20);
        RenderUtils.drawRoundedRect(ctx, addX, inputY, 74, 20, 5, addHover ? c2 : c1);
        ctx.drawText(tr, "+ Add Here", addX + 10, inputY + 6, 0xFFFFFFFF, true);

        // List of waypoints
        WaypointManager wm = AnvarClient.getInstance().getWaypointManager();
        List<Waypoint> list = wm.getWaypoints();
        int curY = wy + 60;
        for (int i = 0; i < list.size() && curY + 26 <= wy + WIN_H - 10; i++) {
            Waypoint wp = list.get(i);
            RenderUtils.drawRoundedRect(ctx, wx + 14, curY, WIN_W - 28, 24, 6, 0xFF161A29);
            ctx.fill(wx + 16, curY + 5, wx + 19, curY + 19, wp.color);
            ctx.drawText(tr, wp.name, wx + 25, curY + 4, wp.enabled ? 0xFFFFFFFF : 0xFF6B7280, true);
            ctx.drawText(tr, wp.x + ", " + wp.y + ", " + wp.z, wx + 25, curY + 14, 0xFF9CA3AF, true);

            int delX = wx + WIN_W - 40;
            boolean delHover = isInside(mouseX, mouseY, delX, curY + 4, 20, 16);
            RenderUtils.drawRoundedRect(ctx, delX, curY + 4, 20, 16, 4, delHover ? 0xFFEF4444 : 0xFF282D3E);
            ctx.drawText(tr, "✕", delX + 7, curY + 8, 0xFFFFFFFF, true);

            curY += 28;
        }

        if (list.isEmpty()) {
            ctx.drawText(tr, "No waypoints yet. Type a name or click '+ Add Here'!", wx + 18, wy + 72, 0xFF6B7280, true);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void addCurrentWaypoint() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        WaypointManager wm = AnvarClient.getInstance().getWaypointManager();
        String name = newName.trim().isEmpty() ? ("Waypoint #" + (wm.getWaypoints().size() + 1)) : newName.trim();
        wm.add(
            name,
            (int) Math.floor(mc.player.getX()),
            (int) Math.floor(mc.player.getY()),
            (int) Math.floor(mc.player.getZ()),
            mc.world.getRegistryKey().getValue().toString()
        );
        newName = "";
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int wx = (this.width - WIN_W) / 2, wy = (this.height - WIN_H) / 2;
        int inputW = WIN_W - 108, inputX = wx + 14, inputY = wy + 30;

        inputFocused = isInside(mx, my, inputX, inputY, inputW, 20);
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (isInside(mx, my, inputX + inputW + 6, inputY, 74, 20)) {
                addCurrentWaypoint();
                return true;
            }
            WaypointManager wm = AnvarClient.getInstance().getWaypointManager();
            int curY = wy + 60;
            for (int i = 0; i < wm.getWaypoints().size() && curY + 26 <= wy + WIN_H - 10; i++) {
                if (isInside(mx, my, wx + WIN_W - 40, curY + 4, 20, 16)) {
                    wm.remove(i);
                    return true;
                }
                if (isInside(mx, my, wx + 14, curY, WIN_W - 60, 24)) {
                    wm.getWaypoints().get(i).enabled = !wm.getWaypoints().get(i).enabled;
                    wm.save();
                    return true;
                }
                curY += 28;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            addCurrentWaypoint();
            return true;
        }
        if (inputFocused && key == GLFW.GLFW_KEY_BACKSPACE && !newName.isEmpty()) {
            newName = newName.substring(0, newName.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (inputFocused && input.isValidChar() && newName.length() < 24) {
            newName += input.asString();
            return true;
        }
        return super.charTyped(input);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
