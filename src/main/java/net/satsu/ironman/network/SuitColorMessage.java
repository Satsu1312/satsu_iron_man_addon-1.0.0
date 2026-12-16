package net.satsu.ironman.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.satsu.ironman.paint.SuitColor;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.function.Supplier;

public record SuitColorMessage(SuitColor color, boolean reset, int rgb) {

    public static SuitColorMessage apply(SuitColor color, int rgb) {
        return new SuitColorMessage(color, false, rgb);
    }

    public static SuitColorMessage reset(SuitColor color) {
        return new SuitColorMessage(color, true, 0);
    }

    public static void encode(SuitColorMessage message, FriendlyByteBuf buf) {
        buf.writeEnum(message.color);
        buf.writeBoolean(message.reset);
        buf.writeInt(message.rgb);
    }

    public static SuitColorMessage decode(FriendlyByteBuf buf) {
        return new SuitColorMessage(buf.readEnum(SuitColor.class), buf.readBoolean(), buf.readInt());
    }

    public static void handle(SuitColorMessage message, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return;
        }

        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> inventory.getStacksHandler("tecnology_armor").ifPresent(handler -> {
            if (handler.getSlots() == 0) {
                return;
            }

            ItemStack stack = handler.getStacks().getStackInSlot(0);
            if (stack.isEmpty()) {
                return;
            }

            if (message.reset) {
                if (stack.getTag() == null || !stack.getTag().contains(message.color.nbtKey())) {
                    return;
                }
                stack.getTag().remove(message.color.nbtKey());
            } else {
                stack.getOrCreateTag().putInt(message.color.nbtKey(), message.rgb & 0xFFFFFF);
            }

            handler.getStacks().setStackInSlot(0, stack);
            player.inventoryMenu.broadcastChanges();
        }));
    }
}
