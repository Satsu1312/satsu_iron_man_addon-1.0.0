package net.satsu.ironman.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.threetag.palladium.client.screen.power.PowersScreen;
import net.threetag.palladium.event.PalladiumClientEvents;

import java.util.Map;

public final class BlueprintBackgrounds {

    private static final int SIZE = 257;
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES = Map.of(
            id("items/recipe_table"), id("textures/gui/power/blueprint.png"),
            id("items/blue_print_iron_heart/main"), id("textures/gui/power/blueprint_red.png"),
            id("items/blue_print_war_machine/main"), id("textures/gui/power/blueprint_gray.png")
    );

    private BlueprintBackgrounds() {
    }

    public static void init() {
        PalladiumClientEvents.RENDER_POWER_SCREEN.register(BlueprintBackgrounds::render);
    }

    private static void render(PowersScreen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, ResourceLocation tab) {
        ResourceLocation texture = tab == null ? null : TEXTURES.get(tab);
        if (texture != null) {
            graphics.blit(texture, screen.width / 2 - 126, screen.height / 2 - 100, 0, 0, SIZE, SIZE, SIZE, SIZE);
        }
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation("satsu_iron_man_addon", path);
    }
}
