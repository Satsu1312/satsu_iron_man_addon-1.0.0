package net.satsu.ironman.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satsu.ironman.util.BlockFilter;
import net.satsu.ironman.util.LookTrace;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

// Works like the old "execute unless block ... run setblock ..." command, without building one every tick.
public class DestroyBlockAbility extends ServerAbility {

    public static final PalladiumProperty<Float> RANGE = new FloatProperty("range").configurable("Range of the ability");
    public static final PalladiumProperty<String> EXCLUDED_TAG = new StringProperty("excluded_tag").configurable("Block or #tag that is never touched");
    public static final PalladiumProperty<String> BLOCKSET = new StringProperty("blockset").configurable("Block placed at the target");
    public static final PalladiumProperty<String> DESTROY = new StringProperty("destroy").configurable("keep, destroy or replace");

    public DestroyBlockAbility() {
        super(Items.STONE);
        this.withProperty(RANGE, 2.0F);
        this.withProperty(EXCLUDED_TAG, "minecraft:air");
        this.withProperty(BLOCKSET, "minecraft:air");
        this.withProperty(DESTROY, "destroy");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player)) {
            return;
        }

        BlockHitResult hit = LookTrace.of(entity, entry.getProperty(RANGE)).block();
        BlockState target = BlockFilter.state(entry.getProperty(BLOCKSET));
        if (hit == null || target == null) {
            return;
        }

        Level level = entity.level();
        BlockPos pos = hit.getBlockPos();
        if (BlockFilter.parse(entry.getProperty(EXCLUDED_TAG)).matches(level.getBlockState(pos))) {
            return;
        }

        switch (entry.getProperty(DESTROY)) {
            case "keep" -> {
                if (!level.isEmptyBlock(pos)) {
                    return;
                }
            }
            case "destroy" -> level.destroyBlock(pos, true);
            default -> Clearable.tryClear(level.getBlockEntity(pos));
        }

        if (level.setBlock(pos, target, 2)) {
            level.blockUpdated(pos, target.getBlock());
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Replaces or destroys the block the player is looking at.";
    }
}
