package net.satsu.ironman.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.satsu.ironman.input.SuitKey;
import net.satsu.ironman.input.SuitKeyState;

import java.util.function.Supplier;

public record SuitKeyMessage(SuitKey key, boolean pressed) {

    public static void encode(SuitKeyMessage message, FriendlyByteBuf buf) {
        buf.writeEnum(message.key);
        buf.writeBoolean(message.pressed);
    }

    public static SuitKeyMessage decode(FriendlyByteBuf buf) {
        return new SuitKeyMessage(buf.readEnum(SuitKey.class), buf.readBoolean());
    }

    public static void handle(SuitKeyMessage message, Supplier<NetworkEvent.Context> context) {
        var player = context.get().getSender();
        if (player != null) {
            SuitKeyState.handle(player, message.key, message.pressed);
        }
    }
}
