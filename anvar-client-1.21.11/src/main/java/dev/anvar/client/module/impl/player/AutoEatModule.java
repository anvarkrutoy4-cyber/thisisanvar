package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.component.DataComponentTypes;

public class AutoEatModule extends Module {
    public final NumberSetting hunger = addSetting(new NumberSetting("Hunger", "Eat when food drops below", 14.0, 2.0, 19.0, 1.0));
    private int prevSlot = -1;
    private boolean eating = false;

    public AutoEatModule() {
        super("AutoEat", "Automatically eats food from hotbar when hungry (Singleplayer only)", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.getHungerManager().getFoodLevel() < hunger.getInt()) {
            int foodSlot = -1;
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).contains(DataComponentTypes.FOOD)) {
                    foodSlot = i;
                    break;
                }
            }
            if (foodSlot != -1) {
                if (!eating) {
                    prevSlot = mc.player.getInventory().getSelectedSlot();
                    mc.player.getInventory().setSelectedSlot(foodSlot);
                    eating = true;
                }
                mc.options.useKey.setPressed(true);
                return;
            }
        }
        stopEating();
    }

    private void stopEating() {
        if (eating && mc.options != null) {
            mc.options.useKey.setPressed(false);
            if (prevSlot != -1 && mc.player != null) mc.player.getInventory().setSelectedSlot(prevSlot);
            eating = false;
            prevSlot = -1;
        }
    }

    @Override
    public void onDisable() { stopEating(); }
}
