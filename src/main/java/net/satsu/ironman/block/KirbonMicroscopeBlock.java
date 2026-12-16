package net.satsu.ironman.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.satsu.ironman.SatsuIronMan;

public class KirbonMicroscopeBlock extends ItemHolderBlock<KirbonMicroscopeBlockEntity> {

    private static final ResourceLocation KIRBON_EXTRACTOR = new ResourceLocation(SatsuIronMan.MOD_ID, "kirbon_extractor");

    public KirbonMicroscopeBlock(Properties properties) {
        super(properties, SatsuBlocks.KIRBON_MICROSCOPE_ENTITY);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(KIRBON_EXTRACTOR);
    }
}
