package dev.anvar.client.module.impl.combat;

import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import net.minecraft.sound.SoundEvents;

public class HitSoundModule extends Module {
    public HitSoundModule() {
        super("HitSound", "Plays a crisp sound when you hit an entity", Category.COMBAT);
    }

    public void onAttack() {
        if (mc.player != null) {
            mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.3f);
        }
    }
}
