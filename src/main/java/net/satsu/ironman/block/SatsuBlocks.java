package net.satsu.ironman.block;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satsu.ironman.SatsuIronMan;

import java.util.function.Supplier;

public final class SatsuBlocks {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SatsuIronMan.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SatsuIronMan.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SatsuIronMan.MOD_ID);

    public static final RegistryObject<ReactorChargerBlock> REACTOR_CHARGER = block("reactor_ark_recharge_on",
            () -> new ReactorChargerBlock(properties(0.3F)));
    public static final RegistryObject<KirbonMicroscopeBlock> KIRBON_MICROSCOPE = block("kirbon_microscope",
            () -> new KirbonMicroscopeBlock(properties(1.0F)));

    public static final RegistryObject<BlockEntityType<ReactorChargerBlockEntity>> REACTOR_CHARGER_ENTITY = BLOCK_ENTITIES.register("reactor_ark_recharge_on",
            () -> BlockEntityType.Builder.of(ReactorChargerBlockEntity::new, REACTOR_CHARGER.get()).build(null));
    public static final RegistryObject<BlockEntityType<KirbonMicroscopeBlockEntity>> KIRBON_MICROSCOPE_ENTITY = BLOCK_ENTITIES.register("kirbon_microscope",
            () -> BlockEntityType.Builder.of(KirbonMicroscopeBlockEntity::new, KIRBON_MICROSCOPE.get()).build(null));

    private SatsuBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }

    private static BlockBehaviour.Properties properties(float destroyTime) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .sound(SoundType.STONE)
                .strength(destroyTime, 0.3F);
    }

    private static <B extends Block> RegistryObject<B> block(String name, Supplier<B> factory) {
        RegistryObject<B> block = BLOCKS.register(name, factory);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
