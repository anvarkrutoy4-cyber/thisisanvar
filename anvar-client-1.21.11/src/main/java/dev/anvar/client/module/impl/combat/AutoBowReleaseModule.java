package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.item.Items;

public class AutoBowReleaseModule extends Module {
    public AutoBowReleaseModule() {
        super("AutoBow", "Releases bow automatically at full charge (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW)) {
            if (mc.player.getItemUseTime() >= 20) {
                mc.interactionManager.stopUsingItem(mc.player);
            }
        }
    }
}
