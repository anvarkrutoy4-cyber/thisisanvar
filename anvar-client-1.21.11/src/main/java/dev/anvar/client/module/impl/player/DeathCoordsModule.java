package dev.anvar.client.module.impl.player;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.text.Text;

public class DeathCoordsModule extends Module {
    private boolean sentForCurrentDeath = false;

    public DeathCoordsModule() {
        super("DeathCoords", "Prints your exact death coordinates in client chat", Category.PLAYER);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.currentScreen instanceof DeathScreen || !mc.player.isAlive()) {
            if (!sentForCurrentDeath) {
                int x = (int) Math.floor(mc.player.getX());
                int y = (int) Math.floor(mc.player.getY());
                int z = (int) Math.floor(mc.player.getZ());
                mc.player.sendMessage(Text.literal("§d[Anvar] §7Died at §f" + x + ", " + y + ", " + z), false);
                sentForCurrentDeath = true;
            }
        } else {
            sentForCurrentDeath = false;
        }
    }
}
