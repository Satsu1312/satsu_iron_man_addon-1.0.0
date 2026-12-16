package net.satsu.ironman.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Architectury keeps custom registries in a plain HashMap, and Palladium and KubeJS fill it from different
// threads while mods are constructed in parallel. Now and then an entry got lost and the game crashed on
// launch with "Registry palladium:... does not exist".
@Mixin(targets = "dev.architectury.registry.registries.forge.RegistrarManagerImpl$RegistryProviderImpl", remap = false)
public abstract class RegistryProviderMixin {

    @Shadow
    @Final
    @Mutable
    private static Map<?, ?> CUSTOM_REGS;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void satsu$makeThreadSafe(CallbackInfo ci) {
        CUSTOM_REGS = new ConcurrentHashMap<>(CUSTOM_REGS);
    }
}
