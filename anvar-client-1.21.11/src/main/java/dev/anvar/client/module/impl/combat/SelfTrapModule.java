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

public class SelfTrapModule extends Module {
    public SelfTrapModule() {
        super("SelfTrap", "Places a protective block above your head (Singleplayer only)", Category.COMBAT);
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

        BlockPos top = mc.player.getBlockPos().up(2);
        if (mc.world.getBlockState(top).isAir()) {
            int prev = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(slot);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new BlockHitResult(Vec3d.ofCenter(top), Direction.DOWN, top, false));
            mc.player.getInventory().setSelectedSlot(prev);
        }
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
