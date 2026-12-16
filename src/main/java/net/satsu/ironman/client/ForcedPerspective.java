package net.satsu.ironman.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ForcedPerspective {

    private static CameraType forced;
    private static CameraType previous;

    private ForcedPerspective() {
    }

    public static void set(int code) {
        forced = switch (code) {
            case 1 -> CameraType.FIRST_PERSON;
            case 2 -> CameraType.THIRD_PERSON_BACK;
            case 3 -> CameraType.THIRD_PERSON_FRONT;
            default -> null;
        };
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        var options = Minecraft.getInstance().options;
        if (forced == null) {
            if (previous != null) {
                options.setCameraType(previous);
                previous = null;
            }
            return;
        }

        if (previous == null) {
            previous = options.getCameraType();
        }
        if (options.getCameraType() != forced) {
            options.setCameraType(forced);
        }
    }
}
