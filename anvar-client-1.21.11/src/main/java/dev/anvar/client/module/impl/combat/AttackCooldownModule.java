package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.setting.BooleanSetting;

public class AttackCooldownModule extends Module {
    public final BooleanSetting onlyWhenCharging = addSetting(new BooleanSetting("Hide When Full", "Only show bar while weapon is recharging", true));

    public AttackCooldownModule() {
        super("AttackBar", "Renders a crisp attack cooldown bar below the crosshair", Category.COMBAT);
        setEnabled(true);
    }
}
