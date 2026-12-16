package net.satsu.ironman.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.satsu.ironman.client.ForcedPerspective;

import java.util.Locale;
import java.util.function.Supplier;

public record ForcePerspectiveMessage(int code) {

    public static int codeOf(String perspective) {
        return switch (perspective.toLowerCase(Locale.ROOT)) {
            case "first_person" -> 1;
            case "third_person_front" -> 3;
            default -> 2;
        };
    }

    public static void encode(ForcePerspectiveMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.code);
    }

    public static ForcePerspectiveMessage decode(FriendlyByteBuf buf) {
        return new ForcePerspectiveMessage(buf.readVarInt());
    }

    public static void handle(ForcePerspectiveMessage message, Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ForcedPerspective.set(message.code));
    }
}
