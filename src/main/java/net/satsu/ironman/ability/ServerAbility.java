package net.satsu.ironman.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.icon.ItemIcon;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalDouble;

// The abilities that used to be KubeJS scripts only ever ran on the server, so they keep doing that.
public abstract class ServerAbility extends Ability {

    protected ServerAbility(ItemLike icon) {
        this.withProperty(ICON, new ItemIcon(icon));
    }

    @Override
    public final void firstTick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (!entity.level().isClientSide) {
            this.onFirstTick(entity, entry, enabled);
        }
    }

    @Override
    public final void tick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (!entity.level().isClientSide) {
            this.onTick(entity, entry, enabled);
        }
    }

    @Override
    public final void lastTick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (!entity.level().isClientSide) {
            this.onLastTick(entity, entry, enabled);
        }
    }

    protected void onFirstTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
    }

    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
    }

    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
    }

    @Nullable
    protected static ResourceLocation id(@Nullable String text) {
        return text == null ? null : ResourceLocation.tryParse(text);
    }

    protected static OptionalDouble adjust(String type, double current, double amount) {
        return switch (type) {
            case "add" -> OptionalDouble.of(current + amount);
            case "subtract" -> OptionalDouble.of(current - amount);
            case "set" -> OptionalDouble.of(amount);
            default -> OptionalDouble.empty();
        };
    }
}
