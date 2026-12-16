package net.satsu.ironman.ability;

import net.satsu.ironman.SatsuIronMan;
import net.satsu.ironman.ability.missile.HomingMissileAbility;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.StringProperty;
import net.threetag.palladiumcore.registry.DeferredRegister;
import virtuoel.pehkui.api.ScaleTypes;

public final class SatsuAbilities {

    private static final DeferredRegister<Ability> ABILITIES = DeferredRegister.create(SatsuIronMan.MOD_ID, Ability.REGISTRY);

    private SatsuAbilities() {
    }

    public static void register() {
        ABILITIES.register("freeze_prevent", FreezePreventAbility::new);
        ABILITIES.register("command", EdgeCommandAbility::new);
        ABILITIES.register("homing_shoulder_missiles", HomingMissileAbility::new);
        ABILITIES.register("target_lock", TargetLockAbility::new);
        ABILITIES.register("force_perspective", ForcePerspectiveAbility::new);
        ABILITIES.register("add_power_per_tick", AddPowerPerTickAbility::new);
        ABILITIES.register("superpower", SuperpowerAbility::new);
        ABILITIES.register("set_property", () -> new SetPropertyAbility<>(new IntegerProperty("number").configurable("Value to set"), 1));
        ABILITIES.register("set_property_string", () -> new SetPropertyAbility<>(new StringProperty("test_value").configurable("Value to set"), "set_value"));
        ABILITIES.register("palladium_property_modifier", PropertyModifierAbility::new);
        ABILITIES.register("scoreboard_ability", ScoreboardAbility::new);
        ABILITIES.register("nbt_modifier", NbtModifierAbility::new);
        ABILITIES.register("item_nbt_modifier", ItemNbtModifierAbility::new);
        ABILITIES.register("uuid_nbt_modifier", UuidNbtModifierAbility::new);
        ABILITIES.register("item_nbt_property_sync", ItemNbtPropertySyncAbility::new);
        ABILITIES.register("multi_attribute_modifier", MultiAttributeModifierAbility::new);
        ABILITIES.register("property_stat_modifier", PropertyStatModifierAbility::new);
        ABILITIES.register("pehkui_property_scale", () -> new PehkuiScaleAbility(ScaleTypes.ATTACK, "satsu_iron_man_addon_scale_damage"));
        ABILITIES.register("pehkui_property_defense_scale", () -> new PehkuiScaleAbility(ScaleTypes.DEFENSE, "satsu_iron_man_addon_scale_defense"));
        ABILITIES.register("curse_of_binding_modifier", CurseOfBindingAbility::new);
        ABILITIES.register("effect_immunity", EffectImmunityAbility::new);
        ABILITIES.register("aoe_effect_modifier", AoeEffectAbility::new);
        ABILITIES.register("multi_effect_modifier", MultiEffectAbility::new);
        ABILITIES.register("item_repairer", ItemRepairerAbility::new);
        ABILITIES.register("curios_slot_durability", CuriosSlotDurabilityAbility::new);
        ABILITIES.register("prevent_drop", PreventDropAbility::new);
        ABILITIES.register("teleport", TeleportAbility::new);
        ABILITIES.register("projectile_with_offset", ProjectileWithOffsetAbility::new);
        ABILITIES.register("particle_dome", ParticleDomeAbility::new);
        ABILITIES.register("destroy_block", DestroyBlockAbility::new);
        ABILITIES.register("mine", MineAbility::new);
        ABILITIES.register("entity_damage", EntityDamageAbility::new);
        ABILITIES.register();
    }
}
