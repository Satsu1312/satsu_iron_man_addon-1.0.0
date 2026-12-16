package net.satsu.ironman.mixin.client;

import net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import software.bernie.geckolib.core.object.Color;

@Mixin(value = GeckoRenderLayerModel.class, remap = false)
public interface GeckoRenderLayerModelAccessor {

    @Accessor("currentColor")
    void satsu$setCurrentColor(Color color);
}
