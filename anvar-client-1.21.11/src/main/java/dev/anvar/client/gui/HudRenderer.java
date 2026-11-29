package dev.anvar.client.gui;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.module.ModuleManager;
import dev.anvar.client.module.impl.combat.*;
import dev.anvar.client.module.impl.hud.*;
import dev.anvar.client.module.impl.misc.ClickGuiModule;
import dev.anvar.client.module.impl.render.CrosshairPlusModule;
import dev.anvar.client.module.impl.render.WaypointsModule;
import dev.anvar.client.waypoint.Waypoint;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HudRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    private boolean wasLeftDown = false;
    private boolean wasRightDown = false;

    public void render(DrawContext ctx, RenderTickCounter tickCounter) {
        if (mc.player == null || mc.options.hudHidden) return;
        if (mc.getDebugHud().shouldShowDebugHud()) return;

        ModuleManager mm = AnvarClient.getInstance().getModuleManager();
        ClickGuiModule guiMod = mm.getModule(ClickGuiModule.class);
        int accentStart = guiMod != null ? guiMod.getAccentStart() : 0xFF8B5CF6;
        int accentEnd = guiMod != null ? guiMod.getAccentEnd() : 0xFF38BDF8;

        TextRenderer tr = mc.textRenderer;
        int screenW = ctx.getScaledWindowWidth();
        int screenH = ctx.getScaledWindowHeight();

        WaypointsModule wpMod = mm.getModule(WaypointsModule.class);
        if (wpMod != null && wpMod.isEnabled()) renderWaypoints(ctx, tr, screenW, screenH);

        LowHealthAlertModule lowHp = mm.getModule(LowHealthAlertModule.class);
        if (lowHp != null && lowHp.isEnabled()) renderLowHealth(ctx, lowHp, screenW, screenH);

        CrosshairPlusModule crosshair = mm.getModule(CrosshairPlusModule.class);
        if (crosshair != null && crosshair.isEnabled()) renderCrosshairPlus(ctx, crosshair, screenW, screenH, accentStart, accentEnd);

        WatermarkModule watermark = mm.getModule(WatermarkModule.class);
        if (watermark != null && watermark.isEnabled()) renderWatermark(ctx, tr, watermark, accentStart, accentEnd);

        ArrayListModule arrayList = mm.getModule(ArrayListModule.class);
        if (arrayList != null && arrayList.isEnabled()) renderArrayList(ctx, tr, mm, arrayList, screenW, accentStart, accentEnd);

        CoordsHUDModule coords = mm.getModule(CoordsHUDModule.class);
        if (coords != null && coords.isEnabled()) renderCoords(ctx, tr, coords, accentStart, accentEnd);

        KeystrokesModule keystrokes = mm.getModule(KeystrokesModule.class);
        if (keystrokes != null && keystrokes.isEnabled()) renderKeystrokes(ctx, tr, keystrokes, accentStart, accentEnd);

        ArmorHUDModule armor = mm.getModule(ArmorHUDModule.class);
        if (armor != null && armor.isEnabled()) renderArmor(ctx, tr, armor, screenW, screenH);

        PotionHUDModule potionHud = mm.getModule(PotionHUDModule.class);
        if (potionHud != null && potionHud.isEnabled()) renderPotions(ctx, tr, potionHud, accentStart, accentEnd);

        StatsHUDModule statsHud = mm.getModule(StatsHUDModule.class);
        if (statsHud != null && statsHud.isEnabled()) {
            double dx = mc.player.getX() - mc.player.lastX;
            double dz = mc.player.getZ() - mc.player.lastZ;
            double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
            renderPill(ctx, tr, statsHud.posX.getInt(), statsHud.posY.getInt(),
                String.format(Locale.ROOT, "Speed: %.1f b/s  |  %d FPS", bps, mc.getCurrentFps()), accentStart, accentEnd);
        }

        BiomeHUDModule biomeHud = mm.getModule(BiomeHUDModule.class);
        if (biomeHud != null && biomeHud.isEnabled() && mc.world != null) {
            String biomeId = mc.world.getBiome(mc.player.getBlockPos()).getIdAsString().replace("minecraft:", "");
            renderPill(ctx, tr, biomeHud.posX.getInt(), biomeHud.posY.getInt(), "Biome: " + biomeId, accentStart, accentEnd);
        }

        ClockHUDModule clockHud = mm.getModule(ClockHUDModule.class);
        if (clockHud != null && clockHud.isEnabled() && mc.world != null) {
            long time = mc.world.getTimeOfDay();
            long day = time / 24000L;
            int ticksInDay = (int) (time % 24000L);
            int hour = ((ticksInDay / 1000) + 6) % 24;
            int min = (int) (((ticksInDay % 1000) / 1000.0) * 60);
            renderPill(ctx, tr, clockHud.posX.getInt(), clockHud.posY.getInt(),
                String.format(Locale.ROOT, "Day %d  |  %02d:%02d", day, hour, min), accentStart, accentEnd);
        }

        HungerHUDModule hungerHud = mm.getModule(HungerHUDModule.class);
        if (hungerHud != null && hungerHud.isEnabled()) {
            int food = mc.player.getHungerManager().getFoodLevel();
            float sat = mc.player.getHungerManager().getSaturationLevel();
            renderPill(ctx, tr, hungerHud.posX.getInt(), hungerHud.posY.getInt(),
                String.format(Locale.ROOT, "Food: %d/20  (Sat: %.1f)", food, sat), accentStart, accentEnd);
        }

        EntityCountHUDModule entHud = mm.getModule(EntityCountHUDModule.class);
        if (entHud != null && entHud.isEnabled() && mc.world != null) {
            int count = 0;
            for (Entity ignored : mc.world.getEntities()) count++;
            renderPill(ctx, tr, entHud.posX.getInt(), entHud.posY.getInt(), "Entities: " + count, accentStart, accentEnd);
        }

        TargetHUDModule targetHud = mm.getModule(TargetHUDModule.class);
        if (targetHud != null && targetHud.isEnabled()) renderTargetHud(ctx, tr, targetHud, accentStart, accentEnd);

        ReachDisplayModule reach = mm.getModule(ReachDisplayModule.class);
        if (reach != null && reach.isEnabled()) {
            renderPill(ctx, tr, reach.posX.getInt(), reach.posY.getInt(),
                String.format(Locale.ROOT, "Reach: %.2f blocks", reach.getLastReach()), accentStart, accentEnd);
        }

        ComboCounterModule combo = mm.getModule(ComboCounterModule.class);
        if (combo != null && combo.isEnabled()) {
            renderPill(ctx, tr, combo.posX.getInt(), combo.posY.getInt(), "Combo: " + combo.getCombo() + "x", accentStart, accentEnd);
        }

        KillCounterModule kc = mm.getModule(KillCounterModule.class);
        if (kc != null && kc.isEnabled()) {
            renderPill(ctx, tr, kc.posX.getInt(), kc.posY.getInt(), "Kills: " + kc.getKills(), accentStart, accentEnd);
        }

        TotemCounterModule totem = mm.getModule(TotemCounterModule.class);
        if (totem != null && totem.isEnabled()) {
            renderPill(ctx, tr, totem.posX.getInt(), totem.posY.getInt(), "Totems: " + totem.getTotemCount(), accentStart, accentEnd);
        }

        AttackCooldownModule attackBar = mm.getModule(AttackCooldownModule.class);
        if (attackBar != null && attackBar.isEnabled()) renderAttackBar(ctx, attackBar, screenW, screenH, accentStart, accentEnd);
    }


    private void renderWaypoints(DrawContext ctx, TextRenderer tr, int screenW, int screenH) {
        if (mc.player == null || mc.world == null || mc.options == null) return;
        String dim = mc.world.getRegistryKey().getValue().toString();
        double fov = mc.options.getFov().getValue();
        double halfFovY = Math.toRadians(fov / 2.0);
        double aspect = (double) screenW / Math.max(1, screenH);
        double halfFovX = Math.atan(Math.tan(halfFovY) * aspect);

        for (Waypoint wp : AnvarClient.getInstance().getWaypointManager().getWaypoints()) {
            if (!wp.enabled || !dim.equals(wp.dimension)) continue;
            double dx = (wp.x + 0.5) - mc.player.getX();
            double dy = (wp.y + 1.0) - mc.player.getEyeY();
            double dz = (wp.z + 0.5) - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double horiz = Math.sqrt(dx * dx + dz * dz);

            double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
            double targetPitch = -Math.toDegrees(Math.atan2(dy, Math.max(0.001, horiz)));
            double yawDiff = Math.toRadians(MathHelper.wrapDegrees((float) (targetYaw - mc.player.getYaw())));
            double pitchDiff = Math.toRadians(targetPitch - mc.player.getPitch());

            int sx, sy;
            String label = wp.name + " (" + (int) Math.round(dist) + "m)";
            int w = tr.getWidth(label) + 12;

            if (Math.abs(yawDiff) < Math.PI / 2.0) {
                sx = (int) (screenW / 2.0 + (Math.tan(yawDiff) / Math.tan(halfFovX)) * (screenW / 2.0));
                sy = (int) (screenH / 2.0 + (Math.tan(pitchDiff) / Math.tan(halfFovY)) * (screenH / 2.0));
                sx = Math.max(w / 2 + 8, Math.min(screenW - w / 2 - 8, sx));
                sy = Math.max(24, Math.min(screenH - 24, sy));
            } else {
                sx = yawDiff > 0 ? screenW - w / 2 - 8 : w / 2 + 8;
                sy = screenH / 2;
            }

            RenderUtils.drawRoundedRect(ctx, sx - w / 2, sy - 8, w, 16, 4, 0xCC11131A);
            ctx.fill(sx - w / 2 + 2, sy - 5, sx - w / 2 + 4, sy + 5, wp.color);
            ctx.drawText(tr, label, sx - w / 2 + 7, sy - 4, 0xFFFFFFFF, true);
        }
    }

    private void renderCrosshairPlus(DrawContext ctx, CrosshairPlusModule mod, int screenW, int screenH, int c1, int c2) {
        int cx = screenW / 2, cy = screenH / 2;
        int size = mod.size.getInt(), gap = mod.gap.getInt();
        int color = RenderUtils.animatedGradient(c1, c2, 0);
        ctx.fill(cx - gap - size, cy, cx - gap, cy + 1, color);
        ctx.fill(cx + gap + 1, cy, cx + gap + 1 + size, cy + 1, color);
        ctx.fill(cx, cy - gap - size, cx + 1, cy - gap, color);
        ctx.fill(cx, cy + gap + 1, cx + 1, cy + gap + 1 + size, color);
    }

    private void renderLowHealth(DrawContext ctx, LowHealthAlertModule mod, int screenW, int screenH) {
        if (mc.player == null) return;
        float hp = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        if (hp >= mod.threshold.getFloat()) return;
        double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 180.0);
        int alpha = (int) (35 + pulse * 55);
        int edge = RenderUtils.withAlpha(0xEF4444, alpha);
        int thickness = 6;
        ctx.fill(0, 0, screenW, thickness, edge);
        ctx.fill(0, screenH - thickness, screenW, screenH, edge);
        ctx.fill(0, thickness, thickness, screenH - thickness, edge);
        ctx.fill(screenW - thickness, thickness, screenW, screenH - thickness, edge);
    }

    private void renderWatermark(DrawContext ctx, TextRenderer tr, WatermarkModule mod, int c1, int c2) {
        StringBuilder sb = new StringBuilder("ANVAR CLIENT");
        if (mod.showFps.isEnabled()) sb.append("  |  ").append(mc.getCurrentFps()).append(" FPS");
        if (mod.showPing.isEnabled() && mc.getNetworkHandler() != null && mc.player != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            int ping = entry != null ? entry.getLatency() : 0;
            sb.append("  |  ").append(ping).append(" ms");
        }
        if (mod.showServer.isEnabled()) {
            String server = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "Singleplayer";
            sb.append("  |  ").append(server);
        }

        String text = sb.toString();
        int padX = 8, w = tr.getWidth(text) + padX * 2, h = 18, x = 10, y = 10;
        RenderUtils.drawSoftShadow(ctx, x, y, w, h, 5, 3);
        RenderUtils.drawRoundedRect(ctx, x, y, w, h, 5, 0xCC11131A);
        if (!mod.style.is("Minimal")) RenderUtils.drawHorizontalGradient(ctx, x + 4, y, w - 8, 2, c1, c2);
        ctx.drawText(tr, text, x + padX, y + 5, 0xFFF3F4F6, true);
    }

    private void renderArrayList(DrawContext ctx, TextRenderer tr, ModuleManager mm, ArrayListModule mod, int screenW, int c1, int c2) {
        List<Module> active = new ArrayList<>();
        for (Module m : mm.getModules()) {
            if (!m.isEnabled()) continue;
            if (mod.hideHudModules.isEnabled() && m.getCategory() == Category.HUD) continue;
            active.add(m);
        }

        Comparator<Module> comparator = mod.sortMode.is("Length")
            ? Comparator.comparingInt((Module m) -> tr.getWidth(formatModuleName(m, mod))).reversed()
            : Comparator.comparing(Module::getName);
        active.sort(comparator);

        int y = 10, idx = 0;
        for (Module m : active) {
            String label = formatModuleName(m, mod);
            int boxW = tr.getWidth(label) + 12, boxH = 14, x = screenW - boxW - 10;
            int accent = RenderUtils.animatedGradient(c1, c2, idx);
            RenderUtils.drawRoundedRect(ctx, x, y, boxW, boxH, 3, 0xB8101219);
            if (mod.accentBar.isEnabled()) ctx.fill(x + boxW - 2, y + 1, x + boxW, y + boxH - 1, accent);
            ctx.drawText(tr, m.getName(), x + 5, y + 3, accent, true);
            String suffix = m.getDisplaySuffix();
            if (mod.showSuffix.isEnabled() && suffix != null && !suffix.isEmpty()) {
                ctx.drawText(tr, " " + suffix, x + 5 + tr.getWidth(m.getName()), y + 3, 0xFF9CA3AF, true);
            }
            y += boxH + 2;
            idx++;
        }
    }

    private String formatModuleName(Module m, ArrayListModule mod) {
        String suffix = m.getDisplaySuffix();
        if (mod.showSuffix.isEnabled() && suffix != null && !suffix.isEmpty()) return m.getName() + " " + suffix;
        return m.getName();
    }

    private void renderCoords(DrawContext ctx, TextRenderer tr, CoordsHUDModule mod, int c1, int c2) {
        if (mc.player == null || mc.world == null) return;
        int x = mod.posX.getInt(), y = mod.posY.getInt();
        int px = (int) Math.floor(mc.player.getX()), py = (int) Math.floor(mc.player.getY()), pz = (int) Math.floor(mc.player.getZ());

        String main = String.format("XYZ: %d, %d, %d", px, py, pz);
        if (mod.showDirection.isEnabled()) main += " [" + mc.player.getHorizontalFacing().name() + "]";

        String sub = null;
        if (mod.showNether.isEnabled()) {
            boolean isNether = mc.world.getRegistryKey() == World.NETHER;
            int nx = isNether ? px * 8 : px / 8, nz = isNether ? pz * 8 : pz / 8;
            sub = (isNether ? "Overworld: " : "Nether: ") + nx + ", " + nz;
        }

        int w = Math.max(tr.getWidth(main), sub != null ? tr.getWidth(sub) : 0) + 14;
        int h = sub != null ? 28 : 18;
        RenderUtils.drawSoftShadow(ctx, x, y, w, h, 5, 2);
        RenderUtils.drawRoundedRect(ctx, x, y, w, h, 5, 0xC411131A);
        ctx.fill(x + 2, y + 4, x + 4, y + h - 4, RenderUtils.animatedGradient(c1, c2, 0));
        ctx.drawText(tr, main, x + 8, y + 5, 0xFFF3F4F6, true);
        if (sub != null) ctx.drawText(tr, sub, x + 8, y + 16, 0xFF9CA3AF, true);
    }

    private void renderKeystrokes(DrawContext ctx, TextRenderer tr, KeystrokesModule mod, int c1, int c2) {
        if (mc.options == null) return;
        long now = System.currentTimeMillis();
        boolean leftDown = mc.options.attackKey.isPressed();
        boolean rightDown = mc.options.useKey.isPressed();
        if (leftDown && !wasLeftDown) leftClicks.add(now);
        if (rightDown && !wasRightDown) rightClicks.add(now);
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
        leftClicks.removeIf(t -> now - t > 1000L);
        rightClicks.removeIf(t -> now - t > 1000L);

        int x = mod.posX.getInt(), y = mod.posY.getInt(), size = 22, gap = 3;
        int accent = RenderUtils.animatedGradient(c1, c2, 0);

        drawKeyBox(ctx, tr, x + size + gap, y, size, size, "W", mc.options.forwardKey.isPressed(), accent);
        drawKeyBox(ctx, tr, x, y + size + gap, size, size, "A", mc.options.leftKey.isPressed(), accent);
        drawKeyBox(ctx, tr, x + size + gap, y + size + gap, size, size, "S", mc.options.backKey.isPressed(), accent);
        drawKeyBox(ctx, tr, x + (size + gap) * 2, y + size + gap, size, size, "D", mc.options.rightKey.isPressed(), accent);

        int curY = y + (size + gap) * 2, totalW = size * 3 + gap * 2;
        if (mod.showMouse.isEnabled()) {
            int halfW = (totalW - gap) / 2;
            drawKeyBox(ctx, tr, x, curY, halfW, 18, "LMB " + leftClicks.size(), leftDown, accent);
            drawKeyBox(ctx, tr, x + halfW + gap, curY, halfW, 18, "RMB " + rightClicks.size(), rightDown, accent);
            curY += 18 + gap;
        }
        if (mod.showSpace.isEnabled()) {
            drawKeyBox(ctx, tr, x, curY, totalW, 14, "SPACE", mc.options.jumpKey.isPressed(), accent);
        }
    }

    private void drawKeyBox(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean pressed, int accent) {
        RenderUtils.drawRoundedRect(ctx, x, y, w, h, 4, pressed ? RenderUtils.withAlpha(accent, 190) : 0xB811131A);
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, pressed ? 0xFFFFFFFF : 0xFFD1D5DB, true);
    }

    private void renderArmor(DrawContext ctx, TextRenderer tr, ArmorHUDModule mod, int screenW, int screenH) {
        if (mc.player == null) return;
        EquipmentSlot[] slots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
        int startX = screenW / 2 + 12, y = screenH - 56;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getEquippedStack(slots[i]);
            if (stack.isEmpty()) continue;
            int itemX = startX + i * 20;
            ctx.drawItem(stack, itemX, y);
            ctx.drawStackOverlay(tr, stack, itemX, y);
            if (mod.showPercentage.isEnabled() && stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int pct = Math.max(0, Math.round(((float) (max - stack.getDamage()) / max) * 100.0f));
                String txt = pct + "%";
                int color = pct > 50 ? 0xFF34D399 : (pct > 20 ? 0xFFFBBF24 : 0xFFF87171);
                ctx.drawText(tr, txt, itemX + (16 - tr.getWidth(txt)) / 2, y - 9, color, true);
            }
        }
    }

    private void renderPotions(DrawContext ctx, TextRenderer tr, PotionHUDModule mod, int c1, int c2) {
        if (mc.player == null) return;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;

        int x = mod.posX.getInt(), y = mod.posY.getInt(), maxW = 90;
        List<String> lines = new ArrayList<>();
        for (StatusEffectInstance inst : effects) {
            int secs = Math.max(0, inst.getDuration() / 20);
            String line = inst.getEffectType().value().getName().getString() + " " + String.format("%d:%02d", secs / 60, secs % 60);
            lines.add(line);
            maxW = Math.max(maxW, tr.getWidth(line) + 16);
        }

        int h = 6 + lines.size() * 12;
        RenderUtils.drawSoftShadow(ctx, x, y, maxW, h, 5, 2);
        RenderUtils.drawRoundedRect(ctx, x, y, maxW, h, 5, 0xC411131A);
        ctx.fill(x + 2, y + 4, x + 4, y + h - 4, RenderUtils.animatedGradient(c1, c2, 0));

        int curY = y + 4;
        for (String line : lines) {
            ctx.drawText(tr, line, x + 8, curY, 0xFFE5E7EB, true);
            curY += 12;
        }
    }

    private void renderTargetHud(DrawContext ctx, TextRenderer tr, TargetHUDModule mod, int c1, int c2) {
        LivingEntity target = mod.getCurrentTarget();
        if (target == null || mc.player == null) return;

        int x = mod.posX.getInt(), y = mod.posY.getInt(), w = 148, h = 42;
        float hp = target.getHealth() + target.getAbsorptionAmount();
        float maxHp = Math.max(1.0f, target.getMaxHealth() + target.getAbsorptionAmount());
        float pct = Math.max(0.0f, Math.min(1.0f, mod.updateAnimatedHealth(hp) / maxHp));

        RenderUtils.drawSoftShadow(ctx, x, y, w, h, 6, 3);
        RenderUtils.drawRoundedRect(ctx, x, y, w, h, 6, 0xD811131A);
        RenderUtils.drawHorizontalGradient(ctx, x + 5, y, w - 10, 2, c1, c2);

        String name = target.getName().getString();
        if (tr.getWidth(name) > w - 16) name = tr.trimToWidth(name, w - 22) + "...";
        ctx.drawText(tr, name, x + 8, y + 7, 0xFFFFFFFF, true);

        String info = String.format(Locale.ROOT, "%.1f HP", hp);
        if (mod.showDistance.isEnabled()) info += String.format(Locale.ROOT, "  •  %.1fm", mc.player.distanceTo(target));
        ctx.drawText(tr, info, x + 8, y + 18, 0xFF9CA3AF, true);

        int barX = x + 8, barY = y + 30, barW = w - 16;
        RenderUtils.drawRoundedRect(ctx, barX, barY, barW, 5, 2, 0xFF232738);
        RenderUtils.drawHorizontalGradient(ctx, barX, barY, Math.max(4, Math.round(barW * pct)), 5, c1, c2);
    }

    private void renderAttackBar(DrawContext ctx, AttackCooldownModule mod, int screenW, int screenH, int c1, int c2) {
        if (mc.player == null) return;
        float progress = mc.player.getAttackCooldownProgress(0.0f);
        if (mod.onlyWhenCharging.isEnabled() && progress >= 1.0f) return;

        int barW = 48, barH = 3, x = (screenW - barW) / 2, y = screenH / 2 + 14;
        RenderUtils.drawRoundedRect(ctx, x, y, barW, barH, 1, 0xAA11131A);
        RenderUtils.drawHorizontalGradient(ctx, x, y, Math.max(1, Math.round(barW * progress)), barH, c1, c2);
    }

    private void renderPill(DrawContext ctx, TextRenderer tr, int x, int y, String text, int c1, int c2) {
        int w = tr.getWidth(text) + 14, h = 16;
        RenderUtils.drawSoftShadow(ctx, x, y, w, h, 4, 2);
        RenderUtils.drawRoundedRect(ctx, x, y, w, h, 4, 0xC411131A);
        ctx.fill(x + 2, y + 3, x + 4, y + h - 3, RenderUtils.animatedGradient(c1, c2, 0));
        ctx.drawText(tr, text, x + 8, y + 4, 0xFFF3F4F6, true);
    }
}
