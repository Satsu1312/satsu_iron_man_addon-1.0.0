package net.satsu.ironman.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ReactorChargerBlockEntity extends ItemHolderBlockEntity {

    private static final double MAX_ENERGY = 10_000_000.0;
    private static final double DEFAULT_CHARGE = 10.0;

    public ReactorChargerBlockEntity(BlockPos pos, BlockState state) {
        super(SatsuBlocks.REACTOR_CHARGER_ENTITY.get(), pos, state);
    }

    @Override
    protected void tickStored(ServerLevel level, ItemStack stored) {
        CompoundTag tag = stored.getTag();
        if (tag == null) {
            return;
        }
        double energy = tag.getDouble("Energy");
        if (energy < MAX_ENERGY) {
            double charge = tag.contains("Energy_Charge") ? tag.getDouble("Energy_Charge") : DEFAULT_CHARGE;
            tag.putDouble("Energy", energy + charge);
            this.setChanged();
        }
    }
}
