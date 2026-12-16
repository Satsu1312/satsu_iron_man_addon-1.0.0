package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

public class BlockCheckCondition extends Condition {

    public static final PalladiumProperty<String> BLOCK = new StringProperty("check_which_block").configurable("The block you are in or on");

    private final ConditionSerializer serializer;
    @Nullable
    private final Block block;

    public BlockCheckCondition(ConditionSerializer serializer, @Nullable Block block) {
        this.serializer = serializer;
        this.block = block;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null || this.block == null) {
            return false;
        }

        BlockPos pos = entity.blockPosition();
        return entity.level().getBlockState(pos).is(this.block) || entity.level().getBlockState(pos.below()).is(this.block);
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(BLOCK, "minecraft:stone");
        }

        @Override
        public Condition make(JsonObject json) {
            ResourceLocation id = ResourceLocation.tryParse(this.getProperty(json, BLOCK));
            Block block = id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            return new BlockCheckCondition(this, block);
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the entity is inside or standing on the given block.";
        }
    }
}
