package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.icon.ItemIcon;

public class FreezePreventAbility extends Ability {

    public FreezePreventAbility() {
        this.withProperty(ICON, new ItemIcon(Items.POWDER_SNOW_BUCKET));
    }

    @Override
    public void tick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (enabled && !entity.level().isClientSide && entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Keeps the entity from freezing in powder snow while enabled.";
    }
}
