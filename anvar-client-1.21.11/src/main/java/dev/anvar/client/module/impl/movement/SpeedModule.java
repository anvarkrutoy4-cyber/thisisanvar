package dev.anvar.client.module.impl.movement;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;

public class SpeedModule extends Module {
    public final NumberSetting multiplier = addSetting(new NumberSetting("Speed", "Movement multiplier", 1.4, 1.0, 3.5, 0.1));

    public SpeedModule() {
        super("Speed", "Boosts ground movement speed (Singleplayer only)", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.options == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.isOnGround() && (mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
            || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed())) {
            Vec3d vel = mc.player.getVelocity();
            double base = 0.22 * multiplier.getValue();
            double yawRad = Math.toRadians(mc.player.getYaw());
            double forward = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
            double strafe = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
            if (forward != 0 || strafe != 0) {
                double moveAngle = Math.atan2(strafe, forward);
                double totalYaw = yawRad - moveAngle;
                mc.player.setVelocity(-Math.sin(totalYaw) * base, vel.y, Math.cos(totalYaw) * base);
            }
        }
    }

    @Override
    public String getDisplaySuffix() {
        return String.format(java.util.Locale.ROOT, "%.1fx", multiplier.getValue());
    }
}
