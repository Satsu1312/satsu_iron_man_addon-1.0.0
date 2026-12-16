package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

public class DampenedByCondition extends Condition {

    public static final PalladiumProperty<String> EFFECT = new StringProperty("effect").configurable("Effect to search for");

    private final ConditionSerializer serializer;
    @Nullable
    private final MobEffect effect;

    public DampenedByCondition(ConditionSerializer serializer, @Nullable MobEffect effect) {
        this.serializer = serializer;
        this.effect = effect;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null) {
            return false;
        }

        return this.effect == null || !entity.hasEffect(this.effect);
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(EFFECT, "minecraft:health_boost");
        }

        @Override
        public Condition make(JsonObject json) {
            ResourceLocation id = ResourceLocation.tryParse(this.getProperty(json, EFFECT));
            MobEffect effect = id == null ? null : BuiltInRegistries.MOB_EFFECT.getOptional(id).orElse(null);
            return new DampenedByCondition(this, effect);
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the entity does not have the given effect.";
        }
    }
}
