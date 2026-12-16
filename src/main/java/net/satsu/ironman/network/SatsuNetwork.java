package net.satsu.ironman.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.satsu.ironman.SatsuIronMan;

public final class SatsuNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SatsuIronMan.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private SatsuNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SuitKeyMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SuitKeyMessage::encode)
                .decoder(SuitKeyMessage::decode)
                .consumerMainThread(SuitKeyMessage::handle)
                .add();
        CHANNEL.messageBuilder(ForcePerspectiveMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ForcePerspectiveMessage::encode)
                .decoder(ForcePerspectiveMessage::decode)
                .consumerMainThread(ForcePerspectiveMessage::handle)
                .add();
        CHANNEL.messageBuilder(SuitColorMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SuitColorMessage::encode)
                .decoder(SuitColorMessage::decode)
                .consumerMainThread(SuitColorMessage::handle)
                .add();
    }
}
