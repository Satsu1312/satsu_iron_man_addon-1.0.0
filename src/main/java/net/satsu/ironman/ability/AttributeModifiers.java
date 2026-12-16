package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.UUID;

// The scripts went through KubeJS' modifyAttribute, which never used the configured UUID directly: it
// hashes the text into a new one. Doing the same keeps these modifiers apart from the ones Palladium adds
// with the plain UUID.
final class AttributeModifiers {

    private AttributeModifiers() {
    }

    static void apply(LivingEntity entity, String attributeId, String identifier, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = instance(entity, attributeId);
        if (instance == null) {
            return;
        }

        UUID id = idFor(identifier);
        AttributeModifier current = instance.getModifier(id);
        if (current != null && current.getAmount() == amount && current.getOperation() == operation) {
            return;
        }

        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, identifier, amount, operation));
    }

    static void remove(LivingEntity entity, String attributeId, String identifier) {
        AttributeInstance instance = instance(entity, attributeId);
        if (instance != null) {
            instance.removeModifier(idFor(identifier));
        }
    }

    @Nullable
    static AttributeModifier.Operation operation(String name) {
        try {
            return AttributeModifier.Operation.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Nullable
    private static AttributeInstance instance(LivingEntity entity, String attributeId) {
        var id = ServerAbility.id(attributeId);
        Attribute attribute = id == null ? null : ForgeRegistries.ATTRIBUTES.getValue(id);
        return attribute == null ? null : entity.getAttribute(attribute);
    }

    private static UUID idFor(String identifier) {
        long hash = identifier.hashCode();
        return new UUID(hash, hash);
    }
}
