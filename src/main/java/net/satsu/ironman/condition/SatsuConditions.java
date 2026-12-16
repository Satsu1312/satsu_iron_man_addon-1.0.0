package net.satsu.ironman.condition;

import net.satsu.ironman.SatsuIronMan;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladiumcore.registry.DeferredRegister;

public final class SatsuConditions {

    private static final DeferredRegister<ConditionSerializer> SERIALIZERS = DeferredRegister.create(SatsuIronMan.MOD_ID, ConditionSerializer.REGISTRY);

    private SatsuConditions() {
    }

    public static void register() {
        SERIALIZERS.register("slot_nbt_check", SlotNbtCheckCondition.Serializer::new);
        SERIALIZERS.register("uuid_nbt_check", SlotNbtCheckCondition.UuidSerializer::new);
        SERIALIZERS.register("slot_nbt_range_check", SlotNbtRangeCondition.Serializer::new);
        SERIALIZERS.register("armor_durability", ArmorDurabilityCondition.Serializer::new);
        SERIALIZERS.register("disable_if_have_power_or_namespace", DisableIfHavePowerOrNamespaceCondition.Serializer::new);
        SERIALIZERS.register("dampened_by", DampenedByCondition.Serializer::new);
        SERIALIZERS.register("height_bool_condition", HeightCondition.Serializer::new);
        SERIALIZERS.register("is_falling", IsFallingCondition.Serializer::new);
        SERIALIZERS.register("is_jumping_up", IsJumpingUpCondition.Serializer::new);
        SERIALIZERS.register("looking_down", () -> new LookingCondition.Serializer(LookingCondition.Direction.DOWN));
        SERIALIZERS.register("looking_up", () -> new LookingCondition.Serializer(LookingCondition.Direction.UP));
        SERIALIZERS.register("looking_right", () -> new LookingCondition.Serializer(LookingCondition.Direction.RIGHT));
        SERIALIZERS.register("looking_left", () -> new LookingCondition.Serializer(LookingCondition.Direction.LEFT));
        SERIALIZERS.register("block_check", BlockCheckCondition.Serializer::new);
        SERIALIZERS.register("inventory_check", InventoryCheckCondition.Serializer::new);
        SERIALIZERS.register("is_hurt", IsHurtCondition.Serializer::new);
        SERIALIZERS.register("hit_condition", HitCondition.Serializer::new);
        SERIALIZERS.register("pdata_boolean", () -> new PersistentBooleanCondition.Serializer("first_join"));
        SERIALIZERS.register("pdata_boolean_toggle", () -> new PersistentBooleanCondition.Serializer("datakey_promp"));
        SERIALIZERS.register();
    }
}
