package net.satsu.ironman.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.satsu.ironman.block.legacy.LegacyHolderData;

public abstract class ItemHolderBlockEntity extends BlockEntity {

    private ItemStack stored = ItemStack.EMPTY;
    private boolean legacyChecked;

    protected ItemHolderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected abstract void tickStored(ServerLevel level, ItemStack stored);

    public static void serverTick(Level level, BlockPos pos, BlockState state, ItemHolderBlockEntity holder) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!holder.legacyChecked) {
            holder.legacyChecked = true;
            if (holder.isEmpty()) {
                LegacyHolderData.claim(serverLevel, pos).ifPresent(holder::setStored);
            }
        }
        if (!holder.isEmpty()) {
            holder.tickStored(serverLevel, holder.stored);
        }
    }

    public boolean isEmpty() {
        return this.stored.isEmpty();
    }

    public void setStored(ItemStack stack) {
        this.stored = stack;
        this.setChanged();
    }

    public ItemStack takeStored() {
        ItemStack stack = this.stored;
        this.stored = ItemStack.EMPTY;
        this.setChanged();
        return stack;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.stored = tag.contains("Item") ? ItemStack.of(tag.getCompound("Item")) : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!this.stored.isEmpty()) {
            tag.put("Item", this.stored.save(new CompoundTag()));
        }
    }
}
