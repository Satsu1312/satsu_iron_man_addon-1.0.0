package net.satsu.ironman.client.paint;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.network.SatsuNetwork;
import net.satsu.ironman.network.SuitColorMessage;
import net.satsu.ironman.paint.SuitColor;
import net.threetag.palladium.client.screen.power.PowersScreen;
import net.threetag.palladium.event.PalladiumClientEvents;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ColorPicker {

    private static final ResourceLocation PANEL = id("textures/gui/power/hud.png");
    private static final ResourceLocation KNOB = id("textures/gui/power/slider_knob.png");
    private static final ResourceLocation BUTTON = id("textures/gui/power/plaque.png");
    private static final ResourceLocation BUTTON_HOVERED = id("textures/gui/power/plaque_hover.png");

    private static final Set<ResourceLocation> TABS = Set.of(
            id("devices/paint_brush"),
            id("iron_man/marks/model_prime/main"),
            id("iron_man/marks/modular_armor/main"),
            id("iron_man/marks/iron_legion_prototype/main"),
            id("iron_man/marks/model_72/main"),
            id("iron_man/marks/model_75/main"),
            id("iron_man/marks/mark_extremis/main"),
            id("big_shot_suit/main"),
            id("iron_man/marks/infamous/main")
    );

    private static final int PICKER_W = 126;
    private static final int PICKER_H = 26;
    private static final int HUE_W = 6;
    private static final int RESYNC_MS = 6000;
    private static final int FALLBACK_RGB = 0x0056E3;

    private static final Map<SuitColor, Hsv> COLORS = new EnumMap<>(SuitColor.class);

    private static SuitColor mode = SuitColor.PRIMARY;
    private static Drag drag = Drag.NONE;
    private static boolean visible;
    private static boolean initialized;
    private static boolean mouseDown;
    private static long lastInteraction;
    private static String hexInput = "";
    private static boolean editingHex;
    private static int mouseX;
    private static int mouseY;

    private static int barX;
    private static int barY;

    private static DynamicTexture svTexture;
    private static ResourceLocation svTextureId;
    private static float svTextureHue = -1;
    private static DynamicTexture hueTexture;
    private static ResourceLocation hueTextureId;

    private ColorPicker() {
    }

    public static void init() {
        PalladiumClientEvents.RENDER_POWER_SCREEN.register(ColorPicker::render);
    }

    private static void render(PowersScreen screen, GuiGraphics graphics, int mx, int my, float partialTick, ResourceLocation tab) {
        Player player = Minecraft.getInstance().player;
        visible = player != null && tab != null && TABS.contains(tab);
        if (!visible) {
            return;
        }

        int panelX = screen.width / 2 - 126;
        int panelY = screen.height / 2 - 100;
        barX = panelX + 40;
        barY = panelY + 200;
        mouseX = mx;
        mouseY = my;

        graphics.blit(PANEL, panelX, panelY, 0, 0, 257, 257, 257, 257);

        // Colours are re-read from the suit after a few idle seconds, so changes made elsewhere show up here.
        if (!initialized || (Util.getMillis() - lastInteraction > RESYNC_MS && drag == Drag.NONE && !mouseDown)) {
            loadFromProperties(player);
            initialized = true;
            lastInteraction = Util.getMillis();
        }

        Hsv hsv = current();
        if (!hoveringHex() && !editingHex) {
            hexInput = String.format(Locale.ROOT, "%06X", hsv.rgb());
        }

        graphics.blit(svTexture(hsv.h), barX, barY, 0, 0, PICKER_W, PICKER_H, PICKER_W, PICKER_H);
        graphics.blit(KNOB, (int) (barX + hsv.s * PICKER_W) - 4, (int) (barY + (1 - hsv.v) * PICKER_H) - 4, 0, 0, 8, 8, 8, 8);

        int hueX = hueX();
        graphics.blit(hueTexture(), hueX, barY, 0, 0, HUE_W, PICKER_H, HUE_W, PICKER_H);
        graphics.blit(KNOB, hueX, (int) (barY + (1 - hsv.h) * PICKER_H) - 2, 0, 0, 3, 3, 8, 8);

        int previewX = previewX();
        boolean hovering = hoveringHex();
        graphics.drawString(Minecraft.getInstance().font, (hovering ? "> #" : "#") + hexInput, previewX - 5, barY + 20, hovering ? 0xFFFF00 : 0xFFFFFF, false);
        graphics.fill(previewX, barY + 2, previewX + 18, barY + 20, 0xFF000000 | hsv.rgb());

        for (Button button : Button.values()) {
            boolean hovered = button.contains(mx, my);
            graphics.blit(hovered ? BUTTON_HOVERED : BUTTON, button.x(), button.y(), 0, 0, button.width, 20, button.width, 20);
            String label = button == Button.MODE ? mode.label() : button.label;
            int textX = button.x() + (button.width - Minecraft.getInstance().font.width(label)) / 2;
            graphics.drawString(Minecraft.getInstance().font, label, textX, button.y() + 6, 0xFFFFFF, false);
        }
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!active(event.getScreen()) || event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }
        mouseDown = true;

        double mx = event.getMouseX();
        double my = event.getMouseY();
        if (inside(mx, my, barX, barY, PICKER_W, PICKER_H)) {
            drag = Drag.SATURATION_VALUE;
        } else if (inside(mx, my, hueX(), barY, HUE_W, PICKER_H)) {
            drag = Drag.HUE;
        } else {
            for (Button button : Button.values()) {
                if (button.contains(mx, my)) {
                    press(button);
                    event.setCanceled(true);
                    return;
                }
            }
            return;
        }

        updateDrag(mx, my);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseDragged(ScreenEvent.MouseDragged.Pre event) {
        if (active(event.getScreen()) && drag != Drag.NONE) {
            updateDrag(event.getMouseX(), event.getMouseY());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            mouseDown = false;
            drag = Drag.NONE;
        }
    }

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!active(event.getScreen()) || !hoveringHex()) {
            return;
        }

        int key = event.getKeyCode();
        boolean handled = true;
        if (Screen.isPaste(key)) {
            String clean = Minecraft.getInstance().keyboardHandler.getClipboard().replace("#", "").trim();
            if (clean.matches("[0-9A-Fa-f]{6}")) {
                hexInput = clean.toUpperCase(Locale.ROOT);
                current().setRgb(Integer.parseInt(hexInput, 16));
                editingHex = false;
                touch();
            }
        } else if (Screen.isCopy(key)) {
            Minecraft.getInstance().keyboardHandler.setClipboard("#" + hexInput);
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) {
            if (hexInput.length() == 6) {
                current().setRgb(Integer.parseInt(hexInput, 16));
                click();
                send(SuitColorMessage.apply(mode, current().rgb()));
                editingHex = false;
                touch();
            }
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            editingHex = true;
            if (!hexInput.isEmpty()) {
                hexInput = hexInput.substring(0, hexInput.length() - 1);
            }
            touch();
        } else {
            handled = isHexKey(key);
        }

        if (handled) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCharTyped(ScreenEvent.CharacterTyped.Pre event) {
        if (!active(event.getScreen()) || !hoveringHex()) {
            return;
        }

        char c = Character.toUpperCase(event.getCodePoint());
        if ((c >= '0' && c <= '9') || (c >= 'A' && c <= 'F')) {
            if (!editingHex) {
                hexInput = "";
                editingHex = true;
            }
            hexInput = hexInput.length() == 6 ? hexInput.substring(1) + c : hexInput + c;
            if (hexInput.length() == 6) {
                current().setRgb(Integer.parseInt(hexInput, 16));
            }
            touch();
            event.setCanceled(true);
        }
    }

    private static void press(Button button) {
        click();
        editingHex = false;
        switch (button) {
            case MODE -> {
                mode = mode.next();
                touch();
            }
            case APPLY -> {
                send(SuitColorMessage.apply(mode, current().rgb()));
                touch();
            }
            case RESET -> {
                send(SuitColorMessage.reset(mode));
                Player player = Minecraft.getInstance().player;
                if (player != null) {
                    loadFromProperties(player);
                }
                lastInteraction = Util.getMillis() - RESYNC_MS;
            }
        }
    }

    private static void updateDrag(double mx, double my) {
        Hsv hsv = current();
        if (drag == Drag.SATURATION_VALUE) {
            hsv.s = clamp((float) (mx - barX) / PICKER_W);
            hsv.v = 1 - clamp((float) (my - barY) / PICKER_H);
        } else if (drag == Drag.HUE) {
            hsv.h = 1 - clamp((float) (my - barY) / PICKER_H);
        }
        editingHex = false;
        touch();
    }

    private static void loadFromProperties(Player player) {
        for (SuitColor color : SuitColor.values()) {
            int value = color.property().get(player);
            COLORS.computeIfAbsent(color, c -> new Hsv()).setRgb(value > 0 ? value : FALLBACK_RGB);
        }
    }

    private static ResourceLocation svTexture(float hue) {
        if (svTexture == null) {
            svTexture = new DynamicTexture(PICKER_W, PICKER_H, false);
            svTextureId = Minecraft.getInstance().getTextureManager().register("satsu_color_picker_sv", svTexture);
        }
        if (hue != svTextureHue) {
            NativeImage image = svTexture.getPixels();
            for (int x = 0; x < PICKER_W; x++) {
                for (int y = 0; y < PICKER_H; y++) {
                    image.setPixelRGBA(x, y, abgr(Hsv.toRgb(hue, (float) x / PICKER_W, 1 - (float) y / PICKER_H)));
                }
            }
            svTexture.upload();
            svTextureHue = hue;
        }
        return svTextureId;
    }

    private static ResourceLocation hueTexture() {
        if (hueTexture == null) {
            hueTexture = new DynamicTexture(HUE_W, PICKER_H, false);
            NativeImage image = hueTexture.getPixels();
            for (int y = 0; y < PICKER_H; y++) {
                int color = abgr(Hsv.toRgb(1 - (float) y / PICKER_H, 1, 1));
                for (int x = 0; x < HUE_W; x++) {
                    image.setPixelRGBA(x, y, color);
                }
            }
            hueTexture.upload();
            hueTextureId = Minecraft.getInstance().getTextureManager().register("satsu_color_picker_hue", hueTexture);
        }
        return hueTextureId;
    }

    private static int abgr(int rgb) {
        return 0xFF000000 | (rgb & 0xFF) << 16 | (rgb & 0xFF00) | (rgb >> 16 & 0xFF);
    }

    private static boolean active(Screen screen) {
        return visible && screen instanceof PowersScreen;
    }

    private static boolean hoveringHex() {
        return inside(mouseX, mouseY, previewX() - 5, barY + 18, 50, 10);
    }

    private static int hueX() {
        return barX + PICKER_W + 5;
    }

    private static int previewX() {
        return barX + 170;
    }

    private static Hsv current() {
        return COLORS.computeIfAbsent(mode, c -> new Hsv());
    }

    private static void touch() {
        lastInteraction = Util.getMillis();
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
    }

    private static void send(SuitColorMessage message) {
        SatsuNetwork.CHANNEL.sendToServer(message);
    }

    private static boolean isHexKey(int key) {
        return (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) || (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_F);
    }

    private static boolean inside(double mx, double my, int x, int y, int width, int height) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    private static float clamp(float value) {
        return Math.max(0F, Math.min(1F, value));
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation("satsu_iron_man_addon", path);
    }

    private enum Drag {
        NONE, SATURATION_VALUE, HUE
    }

    private enum Button {
        MODE(0, 50, null),
        APPLY(55, 40, "Apply"),
        RESET(100, 40, "Reset");

        private final int offset;
        private final int width;
        private final String label;

        Button(int offset, int width, String label) {
            this.offset = offset;
            this.width = width;
            this.label = label;
        }

        private int x() {
            return barX + this.offset;
        }

        private int y() {
            return barY + 30;
        }

        private boolean contains(double mx, double my) {
            return inside(mx, my, this.x(), this.y(), this.width, 20);
        }
    }
}
