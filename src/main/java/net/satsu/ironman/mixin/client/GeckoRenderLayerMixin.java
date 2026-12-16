package net.satsu.ironman.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.threetag.palladium.client.renderer.DynamicColor;
import net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayer;
import net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayerModel;
import net.threetag.palladium.util.context.DataContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.core.object.Color;

// Palladium only applies a layer's tint when it draws the full body, so in first person the arms kept
// whatever colour was left from the last third person frame (plain grey until F5 was pressed once).
@Mixin(value = GeckoRenderLayer.class, remap = false)
public abstract class GeckoRenderLayerMixin {

    @Shadow
    @Final
    public DynamicColor tint;

    @Shadow
    @Final
    private GeckoRenderLayerModel model;

    @Inject(method = "renderArm", at = @At("HEAD"))
    private void satsu$applyTint(DataContext context, HumanoidArm arm, PlayerRenderer playerRenderer, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
        java.awt.Color color = this.tint != null ? this.tint.getColor(context) : null;
        ((GeckoRenderLayerModelAccessor) this.model).satsu$setCurrentColor(color != null
                ? Color.ofRGBA(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha())
                : Color.WHITE);
    }
}
