package net.satsu.ironman.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.input.SuitKey;
import net.satsu.ironman.network.SatsuNetwork;
import net.satsu.ironman.network.SuitKeyMessage;
import net.threetag.palladium.client.PalladiumKeyMappings;
import org.lwjgl.glfw.GLFW;

public final class SuitKeyMappings {

    private static final String CATEGORY = "satsu_iron_man_addon.keys";

    public static final KeyMapping MODULAR = create("modular_key");
    public static final KeyMapping REFRESH_HEAT = create("refresh_heat");
    public static final KeyMapping SHIELD_ENABLING = create("shield_enabling");
    public static final KeyMapping TARGET_LOCK = create("target_lock");
    public static final KeyMapping WEAPONS_SYSTEM = create("weapons_system");

    private static boolean modularDown;

    private SuitKeyMappings() {
    }

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(MODULAR);
        event.register(REFRESH_HEAT);
        event.register(SHIELD_ENABLING);
        event.register(TARGET_LOCK);
        event.register(WEAPONS_SYSTEM);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.player == null) {
            return;
        }

        if (minecraft.screen != null) {
            if (modularDown) {
                send(SuitKey.MODULAR, false);
                modularDown = false;
            }
            return;
        }

        boolean down = MODULAR.isDown();
        if (down != modularDown) {
            send(SuitKey.MODULAR, down);
            modularDown = down;
        }

        sendOnClick(SHIELD_ENABLING, SuitKey.SHIELD_ENABLING);
        sendOnClick(WEAPONS_SYSTEM, SuitKey.WEAPONS_SYSTEM);
        sendOnClick(TARGET_LOCK, SuitKey.TARGET_LOCK);
        sendOnClick(REFRESH_HEAT, SuitKey.REFRESH_HEAT);
    }

    // Palladium consumes clicks of its own open equipment key, so the press is read from the raw
    // input instead of competing with it for consumeClick().
    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS && PalladiumKeyMappings.OPEN_EQUIPMENT.matches(event.getKey(), event.getScanCode())) {
            sendOpenEquipment();
        }
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Post event) {
        if (event.getAction() == GLFW.GLFW_PRESS && PalladiumKeyMappings.OPEN_EQUIPMENT.matchesMouse(event.getButton())) {
            sendOpenEquipment();
        }
    }

    private static void sendOpenEquipment() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.screen == null) {
            send(SuitKey.OPEN_EQUIPMENT, true);
        }
    }

    private static void sendOnClick(KeyMapping mapping, SuitKey key) {
        if (mapping.consumeClick()) {
            send(key, true);
        }
    }

    private static void send(SuitKey key, boolean pressed) {
        SatsuNetwork.CHANNEL.sendToServer(new SuitKeyMessage(key, pressed));
    }

    private static KeyMapping create(String name) {
        return new KeyMapping(CATEGORY + "." + name, InputConstants.UNKNOWN.getValue(), CATEGORY);
    }
}
