package net.satsu.ironman.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.satsu.ironman.SatsuIronMan;

public class KirbonMicroscopeBlockEntity extends ItemHolderBlockEntity {

    private static final ResourceLocation KIRBON_PARTICLE = new ResourceLocation(SatsuIronMan.MOD_ID, "kirbon_particle");
    private static final int INTERVAL = 20;
    private static final double DEFAULT_RATE = 20.0;
    private static final double GOAL = 6000.0;

    public KirbonMicroscopeBlockEntity(BlockPos pos, BlockState state) {
        super(SatsuBlocks.KIRBON_MICROSCOPE_ENTITY.get(), pos, state);
    }

    @Override
    protected void tickStored(ServerLevel level, ItemStack stored) {
        if (level.getGameTime() % INTERVAL != 0) {
            return;
        }

        CompoundTag tag = stored.getOrCreateTag();
        double kirbon = tag.getDouble("kirbon") + (tag.contains("Energy_Charge") ? tag.getDouble("Energy_Charge") : DEFAULT_RATE);

        if (kirbon >= GOAL) {
            kirbon = 0.0;
            BlockPos pos = this.getBlockPos();
            ItemStack reward = new ItemStack(BuiltInRegistries.ITEM.get(KIRBON_PARTICLE));
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, reward));
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 1.2F);
        }

        tag.putDouble("kirbon", kirbon);
        this.setChanged();
    }
}
