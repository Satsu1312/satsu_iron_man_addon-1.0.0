package net.satsu.ironman.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.satsu.ironman.SatsuIronMan;

import java.util.List;

// Nothing plays these from code; they only need to exist so sounds.json and the powers can use them.
public final class SatsuSounds {

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SatsuIronMan.MOD_ID);

    private static final List<String> IDS = List.of(
            "energyblast.throw", "closed.helmet.throw", "striker.dig",
            "striker.dig.repeat", "minigun", "entity.armor.mark_close_mask",
            "entity.armor.mark_open_mask", "entity.armor.nano_mark_open_mask", "entity.armor.nano_mark_close_mask",
            "entity.armor.nano_mark_open_mask_1", "entity.armor.nano_mark_close_mask_1", "repulsor_rivals",
            "repulsor_rivals_potencied", "repulsor_mcu", "repulsor_mcu_potiencied",
            "repulsor_steampower", "repulsor_steampower_potencied", "repulsor_big_shot_blast",
            "repulsor_big_shot_blast_potencied", "rivals_chest_beam", "mcu_chest_beam",
            "big_shot_chest_beam", "fly_sound", "mark_1_fire",
            "taken_teleport", "taken_damage", "mark_6_40_suit_up",
            "nano_weapons", "nanomask", "mcunano",
            "suitup", "superior_enable", "superior_weapon",
            "red_laser", "call_parts_arm", "call_parts_another",
            "call_parts_mask", "call_parts_body", "call_parts_legs",
            "call_parts_head", "entity.armor.walk.sound", "entity.armor.nano_walk.sound",
            "entity.armor.run.sound", "entity.armor.nano_run.sound", "entity.armor.use.vibranuim.blades",
            "entity.armor.repulsor", "entity.armor.land", "entity.armor.holo_shield",
            "entity.armor.suit.up.taken", "entity.armor.shotgun.sound", "entity.armor.fly_sound.fast",
            "entity.armor.mark.46.mask.1", "entity.armor.mark.5.put.sound", "entity.armor.emergency_glove.put.sound",
            "entity.effect.dampened_sonic", "entity.armor.mark.shrink_ability", "entity.armor.war_machine.mark.torret",
            "entity.armor.alert_sound", "entity.armor.missiles_sound", "entity.armor.flare_flames_sound",
            "entity.armor.arm_missile_sound", "entity.armor.repulsor_heat_sound", "entity.sound.button",
            "entity.sound.paint_can", "entity.sound.silver_centurion_emp", "entity.sound.dragon_armor.spinjitzu"
    );

    private SatsuSounds() {
    }

    public static void register(IEventBus modBus) {
        for (String id : IDS) {
            SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(SatsuIronMan.MOD_ID, id)));
        }
        SOUNDS.register(modBus);
    }
}
