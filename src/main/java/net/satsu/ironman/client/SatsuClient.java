package net.satsu.ironman.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.satsu.ironman.client.animation.PoseAnimations;
import net.satsu.ironman.client.hud.ArmorHud;
import net.satsu.ironman.client.hud.SuitHud;
import net.satsu.ironman.client.paint.ColorPicker;

public final class SatsuClient {

    private SatsuClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(SuitKeyMappings::onRegisterKeyMappings);
        MinecraftForge.EVENT_BUS.register(SuitKeyMappings.class);
        modBus.addListener(ArmorHud::onRegisterOverlays);
        MinecraftForge.EVENT_BUS.register(ArmorHud.class);
        modBus.addListener(SuitHud::onRegisterOverlays);
        MinecraftForge.EVENT_BUS.register(SuitHud.class);
        MinecraftForge.EVENT_BUS.register(ForcedPerspective.class);
        PoseAnimations.init();
        BlueprintBackgrounds.init();
        ColorPicker.init();
        MinecraftForge.EVENT_BUS.register(ColorPicker.class);
    }
}
