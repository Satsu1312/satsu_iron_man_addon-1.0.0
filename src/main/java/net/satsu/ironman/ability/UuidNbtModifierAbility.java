package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.ItemSlot;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class UuidNbtModifierAbility extends ServerAbility {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:slot)");
    public static final PalladiumProperty<String> NBT_KEY = new StringProperty("nbtKey").configurable("The NBT key to modify");
    public static final PalladiumProperty<String> USE_PLAYER_UUID = new StringProperty("usePlayerUUID").configurable("Set to true to write the player's UUID");

    public UuidNbtModifierAbility() {
        super(Items.DIAMOND);
        this.withProperty(SLOT, "mainhand");
        this.withProperty(NBT_KEY, "player_main");
        this.withProperty(USE_PLAYER_UUID, "true");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (enabled && entity instanceof Player && "true".equals(entry.getProperty(USE_PLAYER_UUID))) {
            ItemNbtModifierAbility.writeString(entity, ItemSlot.parse(entry.getProperty(SLOT)), entry.getProperty(NBT_KEY), entity.getStringUUID());
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Writes the player's UUID into the item in a slot while enabled.";
    }
}
