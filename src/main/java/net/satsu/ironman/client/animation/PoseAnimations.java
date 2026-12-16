package net.satsu.ironman.client.animation;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.threetag.palladium.client.model.animation.PalladiumAnimation;
import net.threetag.palladium.event.PalladiumClientEvents;
import org.slf4j.Logger;

import java.io.Reader;
import java.util.Map;
import java.util.function.BiConsumer;

public final class PoseAnimations {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FOLDER = "satsu_animations";

    private PoseAnimations() {
    }

    public static void init() {
        PalladiumClientEvents.REGISTER_ANIMATIONS.register(PoseAnimations::load);
    }

    // Palladium rebuilds its animation list on every resource reload and fires this event from inside
    // that reload, so reading the files here keeps them in sync with F3+T and resource pack changes.
    private static void load(BiConsumer<ResourceLocation, PalladiumAnimation> registry) {
        Map<ResourceLocation, Resource> files = Minecraft.getInstance().getResourceManager()
                .listResources(FOLDER, location -> location.getPath().endsWith(".json"));

        files.forEach((file, resource) -> {
            String path = file.getPath();
            ResourceLocation id = new ResourceLocation(file.getNamespace(), path.substring(FOLDER.length() + 1, path.length() - 5));
            try (Reader reader = resource.openAsReader()) {
                registry.accept(id, PoseAnimation.fromJson(JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception e) {
                LOGGER.error("Could not load animation {}", file, e);
            }
        });
    }
}
