package net.satsu.ironman.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.util.MineMode;
import net.satsu.ironman.util.PropertyAccess;

import java.util.List;

public final class SatsuServerEvents {

    private SatsuServerEvents() {
    }

    @SubscribeEvent
    public static void onPlayerJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PropertyAccess.set(player, "satsu_iron_man_addon_player_username", player.getGameProfile().getName());
        }
    }

    // With the suit's mining mode on, blocks broken by hand drop as if mined with silk touch or fortune.
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        MineMode mode = MineMode.of(player);
        if (mode == MineMode.NONE) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, mode.tool());
        if (drops.isEmpty()) {
            return;
        }

        drops.forEach(drop -> Block.popResource(level, pos, drop));
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        event.setCanceled(true);
    }
}
