package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;

public class HitSound extends Module {

    public enum SoundType { ORB, ORBS, NOTE, ANVIL }

    private final ModeSetting<SoundType> sound = new ModeSetting<>("Sound", SoundType.ORB, SoundType.values());
    private final NumberSetting          volume = new NumberSetting("Volume", 1.0, 0.1, 2.0, 0.1);
    private final NumberSetting          pitch  = new NumberSetting("Pitch",  2.0, 0.5, 2.0, 0.1);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public HitSound() {
        super("Hit Sound", "Plays a sound when you successfully hit an entity", Category.COMBAT);
        addSettings(sound, volume, pitch);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null || mc.world == null) return;
        net.minecraft.sound.SoundEvent snd = switch (sound.getValue()) {
            case ORB    -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP.value();
            case ORBS   -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP.value();
            case NOTE   -> SoundEvents.BLOCK_NOTE_BLOCK_HARP.value();
            case ANVIL  -> SoundEvents.BLOCK_ANVIL_LAND.value();
        };
        mc.player.playSound(snd, volume.getFloatValue(), pitch.getFloatValue());
    }
}
