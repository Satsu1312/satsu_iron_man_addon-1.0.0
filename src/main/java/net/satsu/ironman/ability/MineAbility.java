package net.satsu.ironman.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.ForgeRegistries;
import net.satsu.ironman.util.BlockFilter;
import net.satsu.ironman.util.LookTrace;
import net.satsu.ironman.util.MineMode;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.Locale;

public class MineAbility extends ServerAbility {

    public static final PalladiumProperty<Float> RANGE = new FloatProperty("range").configurable("Range of the ability");
    public static final PalladiumProperty<String> EXCLUDED_TAG = new StringProperty("excluded_tag").configurable("Block or #tag that is never mined");
    public static final PalladiumProperty<String> BLOCKSET = new StringProperty("blockset").configurable("Block left behind after mining");
    public static final PalladiumProperty<String> DESTROY = new StringProperty("destroy").configurable("Unused, kept for older power files");

    public MineAbility() {
        super(Items.STONE);
        this.withProperty(RANGE, 2.0F);
        this.withProperty(EXCLUDED_TAG, "minecraft:air");
        this.withProperty(BLOCKSET, "minecraft:air");
        this.withProperty(DESTROY, "destroy");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }

        BlockHitResult hit = LookTrace.of(entity, entry.getProperty(RANGE)).block();
        if (hit == null) {
            return;
        }

        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || BlockFilter.parse(entry.getProperty(EXCLUDED_TAG)).matchesBlockOrTag(state)) {
            return;
        }

        MineMode mode = MineMode.of(entity);
        for (ItemStack drop : Block.getDrops(state, level, pos, level.getBlockEntity(pos), entity, mode.tool())) {
            Block.popResource(level, pos, drop);
        }

        if (mode != MineMode.SILK_TOUCH) {
            int experience = experience(String.valueOf(ForgeRegistries.BLOCKS.getKey(state.getBlock())).toLowerCase(Locale.ROOT), level.random);
            if (experience > 0) {
                level.addFreshEntity(new ExperienceOrb(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, experience));
            }
        }

        BlockState replacement = BlockFilter.state(entry.getProperty(BLOCKSET));
        level.setBlockAndUpdate(pos, replacement == null ? Blocks.AIR.defaultBlockState() : replacement);
    }

    private static int experience(String id, RandomSource random) {
        if (id.contains("spawner")) {
            return random.nextInt(16) + 15;
        }
        if (id.contains("sculk_catalyst")) {
            return 20;
        }
        if (id.contains("sculk_sensor") || id.contains("sculk_shrieker")) {
            return 5;
        }
        if (id.contains("sculk")) {
            return 1;
        }
        if (id.contains("diamond") || id.contains("emerald") || id.contains("ruby") || id.contains("sapphire") || id.contains("topaz") || id.contains("alexandrite")) {
            return random.nextInt(5) + 3;
        }
        if (id.contains("quartz")) {
            return random.nextInt(4) + 2;
        }
        if (id.contains("lapis") || id.contains("redstone")) {
            return random.nextInt(5) + 1;
        }
        if (id.contains("coal")) {
            return random.nextInt(3);
        }
        if (id.contains("nether_gold")) {
            return random.nextInt(2);
        }
        if (id.contains("amethyst_cluster")) {
            return random.nextInt(3) + 1;
        }
        if (id.contains("experience") || id.contains("xp_ore")) {
            return random.nextInt(6) + 2;
        }
        return 0;
    }

    @Override
    public String getDocumentationDescription() {
        return "Mines the block the player is looking at, using the suit's silk touch or fortune mode.";
    }
}
