package net.satsu.ironman.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.satsu.ironman.SatsuIronMan;

import java.util.List;

public final class SatsuEffects {

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, SatsuIronMan.MOD_ID);

    private static final List<Effect> ALL = List.of(
            new Effect("armor_freeze", 0x0377FC),
            new Effect("blind", 0xFFFFFF),
            new Effect("blood", 0x731616),
            new Effect("cyro_freeze", 0xA9E1D9),
            new Effect("dampened_sonic", 0x80F29F),
            new Effect("emp", 0x85F9FF),
            new Effect("emp_damage", 0x85F9FF),
            new Effect("extremis_3_0_infection", 0x65A4F7),
            new Effect("extremis_3_0_stun", 0xBAD5FA),
            new Effect("extremis_cure", 0x0377FC),
            new Effect("extremis_infection", 0x0377FC),
            new Effect("flight_desestablization", 0x0377FC),
            new Effect("nano_health_spray", 0xA3AEBF),
            new Effect("palladium_posioned", 0x77FFEB),
            new Effect("palladium_posioned_cure", 0xEE4646),
            new Effect("paralized", 0x0377FC)
    );

    private SatsuEffects() {
    }

    public static void register(IEventBus modBus) {
        for (Effect effect : ALL) {
            EFFECTS.register(effect.id, () -> new PowerGrantingEffect(effect.id, effect.color));
        }
        EFFECTS.register(modBus);
    }

    private record Effect(String id, int color) {
    }
}
