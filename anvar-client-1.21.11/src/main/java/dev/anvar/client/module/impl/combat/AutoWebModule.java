package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoWebModule extends Module {
    public AutoWebModule() {
        super("AutoWeb", "Places cobwebs at nearby mobs' feet (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }

        int webSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.COBWEB)) {
                webSlot = i;
                break;
            }
        }
        if (webSlot == -1) return;

        for (Entity e : mc.world.getEntities()) {
            if (e instanceof HostileEntity mob && mob.isAlive() && mc.player.distanceTo(mob) <= 4.5) {
                BlockPos pos = mob.getBlockPos();
                if (mc.world.getBlockState(pos).isAir()) {
                    int prev = mc.player.getInventory().getSelectedSlot();
                    mc.player.getInventory().setSelectedSlot(webSlot);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                        new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
                    mc.player.getInventory().setSelectedSlot(prev);
                    break;
                }
            }
        }
    }
}
