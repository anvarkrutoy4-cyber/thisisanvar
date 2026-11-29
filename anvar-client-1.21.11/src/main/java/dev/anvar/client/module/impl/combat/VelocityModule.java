package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;

public class VelocityModule extends Module {
    public final NumberSetting horizontal = addSetting(new NumberSetting("Horizontal", "Horizontal knockback %", 0.0, 0.0, 100.0, 5.0));
    public final NumberSetting vertical = addSetting(new NumberSetting("Vertical", "Vertical knockback %", 0.0, 0.0, 100.0, 5.0));

    private int lastHurtTime = 0;

    public VelocityModule() {
        super("Velocity", "Reduces knockback taken when hit (Singleplayer only)", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.isInSingleplayer()) {
            setEnabled(false);
            return;
        }
        if (mc.player.hurtTime > 0 && mc.player.hurtTime > lastHurtTime) {
            Vec3d vel = mc.player.getVelocity();
            double h = horizontal.getValue() / 100.0;
            double v = vertical.getValue() / 100.0;
            mc.player.setVelocity(vel.x * h, vel.y * v, vel.z * h);
        }
        lastHurtTime = mc.player.hurtTime;
    }

    @Override
    public String getDisplaySuffix() {
        return horizontal.getInt() + "% " + vertical.getInt() + "%";
    }
}
