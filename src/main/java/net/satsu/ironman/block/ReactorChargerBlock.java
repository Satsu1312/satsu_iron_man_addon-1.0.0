package net.satsu.ironman.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.satsu.ironman.SatsuIronMan;

public class ReactorChargerBlock extends ItemHolderBlock<ReactorChargerBlockEntity> {

    private static final TagKey<Item> SUIT_ARMOR = tag("armors/main");
    private static final TagKey<Item> HULKBUSTER_ARMOR = tag("armors/iron_man/hulkbusters/main");
    private static final TagKey<Item> CHARGEABLE = tag("chargable/main");

    public ReactorChargerBlock(Properties properties) {
        super(properties, SatsuBlocks.REACTOR_CHARGER_ENTITY);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return stack.is(SUIT_ARMOR) || stack.is(HULKBUSTER_ARMOR) || stack.is(CHARGEABLE);
    }

    private static TagKey<Item> tag(String path) {
        return ItemTags.create(new ResourceLocation(SatsuIronMan.MOD_ID, path));
    }
}
