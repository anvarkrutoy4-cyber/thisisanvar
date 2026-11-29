package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AutoWeaponModule extends Module {
    public AutoWeaponModule() {
        super("AutoWeapon", "Switches to your strongest sword/axe on attack (Singleplayer only)", Category.COMBAT);
    }

    public void onAttack() {
        if (mc.player == null || !mc.isInSingleplayer()) return;
        int bestSlot = -1;
        int bestScore = 0;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            int score = getWeaponScore(stack.getItem());
            if (score > bestScore) {
                bestScore = score;
                bestSlot = i;
            }
        }

        if (bestSlot != -1 && mc.player.getInventory().getSelectedSlot() != bestSlot) {
            mc.player.getInventory().setSelectedSlot(bestSlot);
        }
    }

    private int getWeaponScore(Item item) {
        if (item == Items.NETHERITE_SWORD) return 10;
        if (item == Items.DIAMOND_SWORD) return 9;
        if (item == Items.NETHERITE_AXE) return 8;
        if (item == Items.DIAMOND_AXE) return 7;
        if (item == Items.IRON_SWORD) return 6;
        if (item == Items.IRON_AXE) return 5;
        if (item == Items.STONE_SWORD) return 4;
        if (item == Items.WOODEN_SWORD) return 3;
        return 0;
    }
}
