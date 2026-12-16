package net.satsu.ironman.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.SatsuProperties;
import net.threetag.palladium.power.ability.AbilityUtil;
import net.threetag.palladium.util.property.PalladiumProperty;
import org.joml.Quaternionf;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class SuitHud {

    private static final ResourceLocation IA_POWER = new ResourceLocation("satsu_iron_man_addon", "ia_stuff/ia");
    private static final String SCAN_UNLOCKED = "see.energy.unlock.lock.1";
    private static final String ARMOR_ON_BODY = "armor_on_body";

    private static final List<Line> LINES = List.of(
            new Line("see.energy.im_wm", 50, 30, p -> percentage(p, "energy_on_hud", SatsuProperties.SATSU_IRON_MAN_IRON_MAN_ENERGY, SatsuProperties.SATSU_IRON_MAN_IRON_MAN_ENERGY_MAX)),
            new Line("see.energy.ih", 50, 30, p -> percentage(p, "energy_on_hud_iron_heart", SatsuProperties.SATSU_IRON_MAN_IRON_HEART_ENERGY, SatsuProperties.SATSU_IRON_MAN_IRON_HEART_ENERGY_MAX)),
            new Line("nanites_count", 50, 200, p -> percentage(p, "nanites_on_hud", SatsuProperties.SATSU_IRON_MAN_NANO_COUNTS, SatsuProperties.SATSU_IRON_MAN_NANO_COUNTS_MAX)),
            new Line(ARMOR_ON_BODY, 50, 40, p -> label(p, "velocity_on_hud", SatsuProperties.SATSU_IRON_MAN_FLIGHT_SPEED_CHOOSE)),
            new Line(ARMOR_ON_BODY, 540, 60, p -> label(p, "left_or_not", SatsuProperties.SATSU_LEFT_ARM)),
            new Line(ARMOR_ON_BODY, 540, 80, p -> label(p, "break_block", SatsuProperties.SATSU_IRON_MAN_ADDON_BREAK_BLOCK_ATTACK)),
            new Line(ARMOR_ON_BODY, 60, 100, p -> label(p, "weapon_system", SatsuProperties.SATSU_ARMOR_WEAPON_SYSTEM)),
            new Line(ARMOR_ON_BODY, 550, 30, SuitHud::armorDurability),
            new Line(SCAN_UNLOCKED, 60, 70, p -> text("X").append(String.valueOf((long) p.getX()))),
            new Line(SCAN_UNLOCKED, 60, 80, p -> text("Y").append(String.valueOf((long) p.getY()))),
            new Line(SCAN_UNLOCKED, 60, 90, p -> text("Z").append(String.valueOf((long) p.getZ()))),
            new Line(SCAN_UNLOCKED, 60, 250, p -> label(p, "night_vision", SatsuProperties.SATSU_IRON_MAN_ADDON_ENABLE_NIGHT_VISION)),
            new Line(SCAN_UNLOCKED, 60, 260, p -> label(p, "scan", SatsuProperties.SATSU_IRON_MAN_ADDON_ENABLE_SCAN)),
            new Line(SCAN_UNLOCKED, 540, 45, p -> label(p, "ia_name", SatsuProperties.SATSU_IRON_MAN_IA_NAME)),
            new Line(ARMOR_ON_BODY, 400, 180, p -> text("km").append(decimal(SpeedTracker.metersPerSecond())))
    );

    private SuitHud() {
    }

    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ia_hud", SuitHud::render);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SpeedTracker.tick(Minecraft.getInstance().player);
        }
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        int color = iaColor(player);
        for (Line line : LINES) {
            if (AbilityUtil.isEnabled(player, IA_POWER, line.ability)) {
                graphics.drawString(gui.getFont(), line.text.apply(player), line.x, line.y, color, false);
            }
        }

        if (AbilityUtil.isEnabled(player, IA_POWER, SCAN_UNLOCKED)) {
            float yaw = (float) (-(player.yBodyRot + 20) * Math.PI / 180);
            // The rotation is built exactly like the old script did so the preview keeps facing the same way.
            Quaternionf pose = new Quaternionf((float) Math.cos(0.5 * yaw), 0, (float) -Math.sin(0.5 * yaw), 0);
            InventoryScreen.renderEntityInInventory(graphics, 60, 170, 30, pose, null, player);
        }
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static MutableComponent text(String key) {
        return Component.translatable("satsu.iron.man.addon.text." + key);
    }

    private static Component label(Player player, String key, PalladiumProperty<?> property) {
        Object value = property.get(player);
        return text(key).append(value == null ? "null" : value.toString());
    }

    private static Component percentage(Player player, String key, PalladiumProperty<Integer> value, PalladiumProperty<Integer> max) {
        int current = value.get(player);
        int total = max.get(player);
        String shown = total == 0 ? "0" : String.valueOf((long) (current * 100.0 / total));
        return text(key).append(shown).append(text("percentage"));
    }

    private static Component armorDurability(Player player) {
        ItemStack stack = CuriosApi.getCuriosInventory(player).resolve()
                .map(inventory -> {
                    ItemStack hulkbuster = firstStack(inventory.getStacksHandler("hulkbuster_armor").orElse(null));
                    return hulkbuster.isEmpty() ? firstStack(inventory.getStacksHandler("tecnology_armor").orElse(null)) : hulkbuster;
                })
                .orElse(ItemStack.EMPTY);

        if (stack.isEmpty()) {
            return text("armor_durablity").append(text("slash")).append("0/0");
        }

        int max = stack.getMaxDamage();
        return text("armor_durablity").append(String.valueOf(max)).append(text("slash")).append(String.valueOf(max - stack.getDamageValue()));
    }

    private static ItemStack firstStack(ICurioStacksHandler handler) {
        return handler == null || handler.getSlots() == 0 ? ItemStack.EMPTY : handler.getStacks().getStackInSlot(0);
    }

    private static int iaColor(Player player) {
        try {
            return Integer.parseInt(SatsuProperties.SATSU_IRON_MAN_IA_COLOR.get(player), 16);
        } catch (NumberFormatException e) {
            return 0xFFFFFF;
        }
    }

    private record Line(String ability, int x, int y, Function<Player, Component> text) {
    }
}
