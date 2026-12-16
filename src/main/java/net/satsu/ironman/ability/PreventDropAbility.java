package net.satsu.ironman.ability;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.power.ability.AbilityUtil;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

// Only stores the item to protect; the drop itself is caught when the item entity joins the world.
public class PreventDropAbility extends ServerAbility {

    public static final PalladiumProperty<String> ITEM = new StringProperty("item").configurable("Item that goes straight back to the player when dropped");
    public static final PalladiumProperty<Boolean> STAY = new BooleanProperty("stay").configurable("Unused, kept for older power files");

    private static final double SEARCH_RANGE = 10;

    public PreventDropAbility() {
        super(Items.STICK);
        this.withProperty(ITEM, "minecraft:stick");
        this.withProperty(STAY, false);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk() || !(event.getEntity() instanceof ItemEntity item)) {
            return;
        }

        Entity owner = item.getOwner();
        if (!(owner instanceof Player player) || !item.getBoundingBox().inflate(SEARCH_RANGE).intersects(owner.getBoundingBox())) {
            return;
        }

        ItemStack stack = item.getItem();
        String itemId = String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
        for (AbilityInstance instance : AbilityUtil.getInstances(player)) {
            if (instance.getConfiguration().getAbility() instanceof PreventDropAbility && itemId.equals(instance.getProperty(ITEM))) {
                ItemHandlerHelper.giveItemToPlayer(player, stack);
                event.setCanceled(true);
                return;
            }
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Gives an item straight back to the player whenever they drop it.";
    }
}
