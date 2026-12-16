package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.PowerManager;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringArrayProperty;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DisableIfHavePowerOrNamespaceCondition extends Condition {

    public static final PalladiumProperty<String[]> POWERS = new StringArrayProperty("powers").configurable("Superpower IDs to check");
    public static final PalladiumProperty<String[]> NAMESPACES = new StringArrayProperty("namespaces").configurable("Namespaces to check (e.g. 'endosym')");
    public static final PalladiumProperty<String[]> IGNORE_POWERS = new StringArrayProperty("ignore_powers").configurable("Superpower IDs to ignore");

    private final ConditionSerializer serializer;
    private final List<ResourceLocation> powers;
    private final Set<String> namespaces;
    private final Set<ResourceLocation> ignored;

    public DisableIfHavePowerOrNamespaceCondition(ConditionSerializer serializer, List<ResourceLocation> powers, Set<String> namespaces, Set<ResourceLocation> ignored) {
        this.serializer = serializer;
        this.powers = powers;
        this.namespaces = namespaces;
        this.ignored = ignored;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null) {
            return false;
        }

        for (ResourceLocation power : this.powers) {
            if (SuperpowerUtil.hasSuperpower(entity, power)) {
                return false;
            }
        }

        if (this.namespaces.isEmpty()) {
            return true;
        }

        var handler = PowerManager.getPowerHandler(entity).orElse(null);

        if (handler == null) {
            return true;
        }

        for (IPowerHolder holder : handler.getPowerHolders().values()) {
            ResourceLocation id = holder.getPower().getId();

            if (this.namespaces.contains(id.getNamespace()) && !this.ignored.contains(id)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(POWERS, new String[0]);
            this.withProperty(NAMESPACES, new String[0]);
            this.withProperty(IGNORE_POWERS, new String[0]);
        }

        @Override
        public Condition make(JsonObject json) {
            return new DisableIfHavePowerOrNamespaceCondition(this,
                    ids(this.getProperty(json, POWERS)).toList(),
                    Arrays.stream(orEmpty(this.getProperty(json, NAMESPACES))).filter(ns -> ns != null && !ns.isBlank()).map(String::trim).collect(Collectors.toUnmodifiableSet()),
                    ids(this.getProperty(json, IGNORE_POWERS)).collect(Collectors.toUnmodifiableSet()));
        }

        @Override
        public String getDocumentationDescription() {
            return "Fails if the entity has one of the given superpowers, or any power from the given namespaces that is not ignored.";
        }

        private static Stream<ResourceLocation> ids(String[] values) {
            return Arrays.stream(orEmpty(values)).map(ResourceLocation::tryParse).filter(Objects::nonNull);
        }

        private static String[] orEmpty(String[] values) {
            return values == null ? new String[0] : values;
        }
    }
}
