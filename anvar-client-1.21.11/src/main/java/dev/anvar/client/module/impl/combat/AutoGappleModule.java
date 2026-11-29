package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AutoGappleModule extends Module {
    public final NumberSetting health = addSetting(new NumberSetting("Health", "Eat gapple below this HP", 10.0, 2.0, 18.0, 1.0));

    private int prevSlot = -1;
    private boolean eating = false;

    public AutoGappleModule() {
        super("AutoGapple", "Eats a Golden Apple from hotbar when HP is low (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        float hp = mc.player.getHealth();
        if (hp < health.getFloat()) {
            int gappleSlot = findGappleSlot();
            if (gappleSlot != -1) {
                if (!eating) {
                    prevSlot = mc.player.getInventory().getSelectedSlot();
                    mc.player.getInventory().setSelectedSlot(gappleSlot);
                    eating = true;
                }
                mc.options.useKey.setPressed(true);
                return;
            }
        }
        stopEating();
    }

    private int findGappleSlot() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE)) return i;
        }
        return -1;
    }

    private void stopEating() {
        if (eating && mc.options != null) {
            mc.options.useKey.setPressed(false);
            if (prevSlot != -1 && mc.player != null) {
                mc.player.getInventory().setSelectedSlot(prevSlot);
            }
            eating = false;
            prevSlot = -1;
        }
    }

    @Override
    public void onDisable() {
        stopEating();
    }
}
