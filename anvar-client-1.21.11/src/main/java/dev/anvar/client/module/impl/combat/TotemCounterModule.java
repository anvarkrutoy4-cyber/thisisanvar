package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class TotemCounterModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("X", "Horizontal position", 10, 0, 1920, 2));
    public final NumberSetting posY = addSetting(new NumberSetting("Y", "Vertical position", 216, 0, 1080, 2));

    public TotemCounterModule() {
        super("TotemCounter", "Displays how many Totems of Undying you are carrying", Category.COMBAT);
    }

    public int getTotemCount() {
        if (mc.player == null) return 0;
        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}
