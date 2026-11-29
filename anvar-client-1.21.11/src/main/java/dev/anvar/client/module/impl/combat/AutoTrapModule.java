package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoTrapModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Target search range", 4.5, 2.5, 6.0, 0.5));
    public final NumberSetting blocksPerTick = addSetting(new NumberSetting("BPT", "Blocks placed per tick", 2.0, 1.0, 6.0, 1.0));

    public AutoTrapModule() {
        super("AutoTrap", "Traps nearby hostile mobs in blocks/obsidian (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }

        int blockSlot = findBlockSlot();
        if (blockSlot == -1) return;

        LivingEntity target = null;
        double best = range.getValue();
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof HostileEntity mob && mob.isAlive()) {
                double d = mc.player.distanceTo(mob);
                if (d <= best) {
                    best = d;
                    target = mob;
                }
            }
        }
        if (target == null) return;

        BlockPos base = target.getBlockPos();
        BlockPos[] offsets = {
            base.north(), base.south(), base.east(), base.west(),
            base.north().up(), base.south().up(), base.east().up(), base.west().up(),
            base.up(2)
        };

        int prevSlot = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(blockSlot);
        int placed = 0;
        for (BlockPos pos : offsets) {
            if (placed >= blocksPerTick.getInt()) break;
            if (mc.world.getBlockState(pos).isAir()) {
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                    new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
                placed++;
            }
        }
        mc.player.getInventory().setSelectedSlot(prevSlot);
    }

    private int findBlockSlot() {
        if (mc.player == null) return -1;
        int fallback = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.OBSIDIAN)) return i;
            if (fallback == -1 && s.getItem() instanceof BlockItem) fallback = i;
        }
        return fallback;
    }
}
