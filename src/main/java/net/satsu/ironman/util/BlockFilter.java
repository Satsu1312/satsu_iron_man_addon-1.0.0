package net.satsu.ironman.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

public record BlockFilter(@Nullable Block block, @Nullable TagKey<Block> tag) {

    public static BlockFilter parse(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("#")) {
            ResourceLocation id = ResourceLocation.tryParse(trimmed.substring(1));
            return new BlockFilter(null, id == null ? null : TagKey.create(Registries.BLOCK, id));
        }

        ResourceLocation id = ResourceLocation.tryParse(trimmed);
        Block block = id == null ? null : ForgeRegistries.BLOCKS.getValue(id);
        return new BlockFilter(block, id == null ? null : TagKey.create(Registries.BLOCK, id));
    }

    public boolean matches(BlockState state) {
        return this.block != null ? state.is(this.block) : this.tag != null && state.is(this.tag);
    }

    public boolean matchesBlockOrTag(BlockState state) {
        return (this.block != null && state.is(this.block)) || (this.tag != null && state.is(this.tag));
    }

    @Nullable
    public static BlockState state(String text) {
        ResourceLocation id = ResourceLocation.tryParse(text.trim());
        Block block = id == null ? null : ForgeRegistries.BLOCKS.getValue(id);
        return block == null ? null : block.defaultBlockState();
    }
}
