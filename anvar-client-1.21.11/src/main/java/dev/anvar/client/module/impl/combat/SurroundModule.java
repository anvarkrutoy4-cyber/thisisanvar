package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class SurroundModule extends Module {
    public SurroundModule() {
        super("Surround", "Surrounds your feet with obsidian/blocks (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        int slot = findBlockSlot();
        if (slot == -1) return;

        BlockPos base = mc.player.getBlockPos();
        BlockPos[] ring = { base.north(), base.south(), base.east(), base.west() };
        int prevSlot = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(slot);
        for (BlockPos pos : ring) {
            if (mc.world.getBlockState(pos).isAir()) {
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                    new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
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
