package net.satsu.ironman.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.SatsuIronMan;
import net.satsu.ironman.util.ItemSlot;
import net.satsu.ironman.util.MineMode;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.util.ScoreboardUtil;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SatsuCommands {

    private static final TagKey<Block> NO_DESTROY = TagKey.create(Registries.BLOCK, new ResourceLocation(SatsuIronMan.MOD_ID, "no_destroy"));
    private static final Pattern ENCHANTMENT = Pattern.compile("^(minecraft)([a-z_]+)(\\d+)$", Pattern.CASE_INSENSITIVE);
    private static final List<String> SUIT_COLOR_KEYS = List.of("main_color", "secondary_color", "thirty_color", "beam_core_color", "beam_glow_color");
    private static final List<String> ARMOR_STAND_PROPERTIES = List.of(
            "satsu_iron_man_addon_mark_property", "satsu_iron_man_addon.PrimaryColour", "satsu_iron_man_addon.SecondaryColour",
            "satsu_iron_man_addon.TertiaryColour", "satsu_iron_man_addon_beam_core_color");

    private SatsuCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(setInteger("satsu_set_flight_speed", "satsu_iron_man_flight_speed_choose"));
        dispatcher.register(setInteger("satsu_set_tech_points", "satsu_iron_man_tech_knowledge_points"));
        dispatcher.register(setInteger("satsu_set_mark_80_drone_quantity", "satsu_iron_man_mark_80_drone_quantity"));

        dispatcher.register(Commands.literal("satsu_set_property")
                .then(Commands.argument("property", StringArgumentType.string())
                        .then(Commands.argument("value", IntegerArgumentType.integer())
                                .executes(SatsuCommands::setProperty))));

        dispatcher.register(Commands.literal("satsu_set_scale")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("value", FloatArgumentType.floatArg())
                        .executes(SatsuCommands::setScale)));

        dispatcher.register(Commands.literal("satsu_iron_man_reset_custom_color").executes(SatsuCommands::resetColor));

        dispatcher.register(Commands.literal("satsu_armor_stand_string")
                .executes(context -> copyToArmorStand(context, 10, ARMOR_STAND_PROPERTIES)));
        dispatcher.register(Commands.literal("satsu_remote_armor_stand")
                .executes(context -> copyToArmorStand(context, 3, List.of("satsu_iron_man_addon_player_username"))));

        dispatcher.register(Commands.literal("satsu_repair_item")
                .then(Commands.argument("slot", StringArgumentType.string())
                        .executes(SatsuCommands::repairItem)));

        dispatcher.register(Commands.literal("satsu_set_item_nbt")
                .then(Commands.argument("slot", StringArgumentType.string())
                        .then(Commands.argument("nbtKey", StringArgumentType.string())
                                .then(Commands.argument("nbtValue", StringArgumentType.string())
                                        .executes(SatsuCommands::setItemNbt)))));

        dispatcher.register(Commands.literal("satsu_destroy")
                .then(Commands.argument("from", BlockPosArgument.blockPos())
                        .then(Commands.argument("to", BlockPosArgument.blockPos())
                                .executes(SatsuCommands::destroy))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> setInteger(String name, String property) {
        return Commands.literal(name)
                .then(Commands.argument("number", IntegerArgumentType.integer())
                        .executes(context -> withPlayer(context, player -> {
                            int value = IntegerArgumentType.getInteger(context, "number");
                            PropertyAccess.set(player, property, value);
                            return value;
                        })));
    }

    private static int setProperty(CommandContext<CommandSourceStack> context) {
        return withPlayer(context, player -> {
            String property = StringArgumentType.getString(context, "property");
            int value = IntegerArgumentType.getInteger(context, "value");
            PropertyAccess.set(player, property, value);
            context.getSource().sendSuccess(() -> Component.literal("Propiedad '" + property + "' establecida en " + value), true);
            return value;
        });
    }

    private static int setScale(CommandContext<CommandSourceStack> context) {
        return withPlayer(context, player -> {
            float value = FloatArgumentType.getFloat(context, "value");
            if (value < 0.2F || value > 5.0F) {
                return 0;
            }
            PropertyAccess.set(player, "satsu_iron_man_addon_scale_damage", value);
            return 1;
        });
    }

    private static int resetColor(CommandContext<CommandSourceStack> context) {
        return withPlayer(context, player -> {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!chest.isEmpty()) {
                CompoundTag tag = chest.getOrCreateTag();
                SUIT_COLOR_KEYS.forEach(tag::remove);
                player.inventoryMenu.broadcastChanges();
            }
            return 1;
        });
    }

    private static int copyToArmorStand(CommandContext<CommandSourceStack> context, double radius, List<String> properties) {
        return withPlayer(context, player -> {
            int graveId = ScoreboardUtil.getScore(player, "grave.ID");
            ArmorStand stand = player.level().getEntitiesOfClass(ArmorStand.class, player.getBoundingBox().inflate(radius),
                            candidate -> ScoreboardUtil.getScore(candidate, "grave.ID") == graveId).stream()
                    .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(player)))
                    .orElse(null);
            if (stand == null) {
                return 0;
            }

            for (String property : properties) {
                Object value = PropertyAccess.get(player, property);
                if (value != null) {
                    PropertyAccess.set(stand, property, value);
                }
            }
            return 1;
        });
    }

    private static int repairItem(CommandContext<CommandSourceStack> context) {
        return withPlayer(context, player -> {
            ItemSlot slot = slot(StringArgumentType.getString(context, "slot"));
            ItemStack stack = slot.get(player);
            if (stack.isEmpty() || !stack.isDamageableItem() || stack.getDamageValue() == 0) {
                return 0;
            }
            ItemStack repaired = stack.copy();
            repaired.setDamageValue(0);
            slot.set(player, repaired);
            return 1;
        });
    }

    private static int setItemNbt(CommandContext<CommandSourceStack> context) {
        return withPlayer(context, player -> {
            ItemSlot slot = slot(StringArgumentType.getString(context, "slot"));
            String key = StringArgumentType.getString(context, "nbtKey");
            String value = StringArgumentType.getString(context, "nbtValue");
            ItemStack stack = slot.get(player);
            if (stack.isEmpty()) {
                player.sendSystemMessage(Component.literal("No hay ítem en ese slot.").withStyle(style -> style.withColor(0xFF5555)));
                return 0;
            }

            ItemStack changed = stack.copy();
            CompoundTag tag = changed.getOrCreateTag();
            boolean remove = value.toLowerCase(Locale.ROOT).equals("remove");
            if (key.equals("Enchantments")) {
                ListTag enchantments = remove ? new ListTag() : tag.getList(key, Tag.TAG_COMPOUND);
                if (!remove) {
                    Matcher matcher = ENCHANTMENT.matcher(value);
                    if (!matcher.matches()) {
                        player.sendSystemMessage(Component.literal("Formato inválido. Usa minecraftsharpness5").withStyle(style -> style.withColor(0xFF5555)));
                        return 0;
                    }
                    CompoundTag enchantment = new CompoundTag();
                    enchantment.putString("id", matcher.group(1) + ":" + matcher.group(2));
                    enchantment.putShort("lvl", (short) Math.max(1, Integer.parseInt(matcher.group(3))));
                    enchantments.add(enchantment);
                }
                tag.put(key, enchantments);
            } else if (remove) {
                tag.remove(key);
            } else {
                tag.putString(key, value);
            }
            slot.set(player, changed);
            return 1;
        });
    }

    private static int destroy(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerLevel level = context.getSource().getLevel();
        BlockPos from = BlockPosArgument.getLoadedBlockPos(context, "from");
        BlockPos to = BlockPosArgument.getLoadedBlockPos(context, "to");
        ItemStack tool = MineMode.of(player).tool();

        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.is(NO_DESTROY)) {
                continue;
            }
            for (ItemStack drop : Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, tool)) {
                Block.popResource(level, pos, drop);
            }
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        return 1;
    }

    private static ItemSlot slot(String name) {
        return ItemSlot.parse(name.startsWith("curios_") ? ItemSlot.CURIOS_PREFIX + name.substring("curios_".length()) : name);
    }

    private static int withPlayer(CommandContext<CommandSourceStack> context, ToIntFunction<ServerPlayer> action) {
        ServerPlayer player = context.getSource().getPlayer();
        return player == null ? 0 : action.applyAsInt(player);
    }
}
