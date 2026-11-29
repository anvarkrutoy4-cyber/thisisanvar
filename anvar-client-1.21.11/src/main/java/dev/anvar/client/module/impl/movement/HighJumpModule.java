package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;

public class HighJumpModule extends Module {
    public final NumberSetting boost = addSetting(new NumberSetting("Boost", "Extra upward jump velocity", 0.25, 0.05, 0.8, 0.05));
    private boolean wasJumping = false;

    public HighJumpModule() {
        super("HighJump", "Increases jump height (Singleplayer only)", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        boolean jumping = mc.options.jumpKey.isPressed();
        if (jumping && !wasJumping && mc.player.isOnGround()) {
            Vec3d vel = mc.player.getVelocity();
            mc.player.setVelocity(vel.x, 0.42 + boost.getValue(), vel.z);
        }
        wasJumping = jumping;
    }
}
