package net.satsu.ironman.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.SatsuProperties;
import net.threetag.palladium.client.dynamictexture.TextureReference;
import net.threetag.palladium.entity.FlightHandler;
import net.threetag.palladium.entity.PalladiumPlayerExtension;
import net.threetag.palladium.power.ability.Abilities;
import net.threetag.palladium.power.ability.AbilityUtil;
import net.threetag.palladium.power.ability.GuiOverlayAbility;
import net.threetag.palladium.util.context.DataContext;

import java.util.HashSet;
import java.util.Set;

public final class ArmorHud {

    private static final TextureReference BASE = TextureReference.parse("#satsu_iron_man_addon:armor_hud/armor_hud");
    private static final TextureReference COMPASS = TextureReference.parse("#satsu_iron_man_addon:armor_hud/compass");
    private static final TextureReference FLIGHT_CENTER = TextureReference.parse("#satsu_iron_man_addon:armor_hud/flight_center");
    private static final TextureReference FLIGHT_ARROWS = TextureReference.parse("#satsu_iron_man_addon:armor_hud/flight_arrows");

    private static final float SCREEN_WIDTH = 1920;
    private static final float SCREEN_HEIGHT = 1080;
    private static final Layer CENTER = new Layer(651, 415, 898, 665);
    private static final Layer ARROWS = new Layer(803, 93, 746, 987);

    private static final int COMPASS_WIDTH = 2000;
    private static final int COMPASS_HEIGHT = 53;
    private static final float COMPASS_SCALE = 1.4F;
    private static final float COMPASS_HALF_SPAN = 0.445F;
    private static final int FADE_STEPS = 10;
    private static final float FADE_SHARE = 0.12F;

    private static final float BANK_PER_DEGREE = 2F;
    private static final float MAX_BANK = 35F;
    private static final float BANK_SMOOTHING = 0.25F;

    private static final Set<ResourceLocation> SMOOTHED = new HashSet<>();

    private static float lastYaw = Float.NaN;
    private static float bank;
    private static float prevBank;

    private ArmorHud() {
    }

    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("armor_hud", ArmorHud::render);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        prevBank = bank;
        if (player == null) {
            lastYaw = Float.NaN;
            bank = prevBank = 0;
            return;
        }

        // Mouse movement also shifts yRotO, so the turn rate has to be measured against our own last sample.
        float turn = Float.isNaN(lastYaw) ? 0 : Mth.wrapDegrees(player.getYRot() - lastYaw);
        lastYaw = player.getYRot();
        float target = Mth.clamp(-turn * BANK_PER_DEGREE, -MAX_BANK, MAX_BANK);
        bank += (target - bank) * BANK_SMOOTHING;
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !isArmorHudShown(player)) {
            return;
        }

        DataContext context = DataContext.forEntity(player);
        RenderSystem.enableBlend();
        drawCompass(graphics, texture(COMPASS, context), player.getViewYRot(partialTick), width, height);

        if (isFlightView(player, partialTick)) {
            drawLayer(graphics, texture(FLIGHT_CENTER, context), CENTER, width, height, 0);
            drawLayer(graphics, texture(FLIGHT_ARROWS, context), ARROWS, width, height, Mth.lerp(partialTick, prevBank, bank));
        }

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    private static boolean isArmorHudShown(LocalPlayer player) {
        return AbilityUtil.getEnabledInstances(player, Abilities.GUI_OVERLAY.get()).stream()
                .anyMatch(instance -> BASE.equals(instance.getProperty(GuiOverlayAbility.TEXTURE)));
    }

    private static boolean isFlightView(LocalPlayer player, float partialTick) {
        if (!"on".equals(SatsuProperties.SATSU_IRON_MAN_HUD_HORIZON_LOCK.get(player)) || !(player instanceof PalladiumPlayerExtension extension)) {
            return false;
        }

        FlightHandler flight = extension.palladium$getFlightHandler();
        return flight.getHoveringAnimation(partialTick) > 0 || flight.getFlightAnimation(partialTick) > 0;
    }

    private static void drawCompass(GuiGraphics graphics, ResourceLocation texture, float yaw, int width, int height) {
        float scale = height / SCREEN_HEIGHT * COMPASS_SCALE;
        float stripWidth = COMPASS_WIDTH * scale;
        // The strip is labelled with the same yaw the F3 screen shows as Facing, with 0 in the middle.
        float heading = Mth.positiveModulo(yaw, 360);
        float start = Mth.positiveModulo(width / 2F - (COMPASS_WIDTH / 2F + heading * COMPASS_WIDTH / 360F) * scale, stripWidth) - stripWidth;

        int left = Math.round(width * (0.5F - COMPASS_HALF_SPAN));
        int right = Math.round(width * (0.5F + COMPASS_HALF_SPAN));
        int bottom = Mth.ceil(COMPASS_HEIGHT * scale);
        float step = (right - left) * FADE_SHARE / FADE_STEPS;

        for (int i = 0; i < FADE_STEPS; i++) {
            float alpha = (i + 1F) / (FADE_STEPS + 1F);
            drawCompassSlice(graphics, texture, start, stripWidth, scale, Math.round(left + i * step), Math.round(left + (i + 1) * step), bottom, alpha);
            drawCompassSlice(graphics, texture, start, stripWidth, scale, Math.round(right - (i + 1) * step), Math.round(right - i * step), bottom, alpha);
        }

        drawCompassSlice(graphics, texture, start, stripWidth, scale, Math.round(left + FADE_STEPS * step), Math.round(right - FADE_STEPS * step), bottom, 1);
    }

    private static void drawCompassSlice(GuiGraphics graphics, ResourceLocation texture, float start, float stripWidth, float scale, int x0, int x1, int bottom, float alpha) {
        if (x1 <= x0) {
            return;
        }

        graphics.enableScissor(x0, 0, x1, bottom);
        RenderSystem.setShaderColor(1, 1, 1, alpha);
        for (float x = start; x < x1; x += stripWidth) {
            if (x + stripWidth > x0) {
                graphics.pose().pushPose();
                graphics.pose().translate(x, 0, 0);
                graphics.pose().scale(scale, scale, 1);
                graphics.blit(texture, 0, 0, 0, 0, COMPASS_WIDTH, COMPASS_HEIGHT, COMPASS_WIDTH, COMPASS_HEIGHT);
                graphics.pose().popPose();
            }
        }
        graphics.disableScissor();
    }

    private static void drawLayer(GuiGraphics graphics, ResourceLocation texture, Layer layer, int width, int height, float angle) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics.pose().pushPose();
        graphics.pose().translate(width / 2F, height / 2F, 0);
        if (angle != 0) {
            graphics.pose().mulPose(Axis.ZP.rotationDegrees(angle));
        }
        graphics.pose().scale(width / SCREEN_WIDTH, height / SCREEN_HEIGHT, 1);
        graphics.blit(texture, layer.x - (int) (SCREEN_WIDTH / 2), layer.y - (int) (SCREEN_HEIGHT / 2), 0, 0, layer.width, layer.height, layer.width, layer.height);
        graphics.pose().popPose();
    }

    private static ResourceLocation texture(TextureReference reference, DataContext context) {
        ResourceLocation id = reference.getTexture(context);
        // These layers are drawn far below their native size and the arrows rotate, so linear filtering keeps them from shimmering.
        if (SMOOTHED.add(id)) {
            Minecraft.getInstance().getTextureManager().getTexture(id).setFilter(true, false);
        }
        return id;
    }

    private record Layer(int x, int y, int width, int height) {
    }
}
