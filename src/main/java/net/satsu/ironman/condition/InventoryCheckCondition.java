package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

public class InventoryCheckCondition extends Condition {

    public static final PalladiumProperty<String> ITEM = new StringProperty("item").configurable("The item you want");
    public static final PalladiumProperty<Integer> AMOUNT = new IntegerProperty("amount").configurable("The amount of the item you want");

    private final ConditionSerializer serializer;
    @Nullable
    private final Item item;
    private final int amount;

    public InventoryCheckCondition(ConditionSerializer serializer, @Nullable Item item, int amount) {
        this.serializer = serializer;
        this.item = item;
        this.amount = amount;
    }

    @Override
    public boolean active(DataContext context) {
        return this.item != null
                && context.getLivingEntity() instanceof Player player
                && player.getInventory().countItem(this.item) >= this.amount;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(ITEM, null);
            this.withProperty(AMOUNT, 1);
        }

        @Override
        public Condition make(JsonObject json) {
            String itemId = this.getProperty(json, ITEM);
            ResourceLocation id = itemId == null ? null : ResourceLocation.tryParse(itemId);
            Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            return new InventoryCheckCondition(this, item, this.getProperty(json, AMOUNT));
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the player carries at least the given amount of an item.";
        }
    }
}
