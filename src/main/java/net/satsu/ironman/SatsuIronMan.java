package net.satsu.ironman;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.satsu.ironman.ability.CuriosSlotDurabilityAbility;
import net.satsu.ironman.ability.PreventDropAbility;
import net.satsu.ironman.ability.SatsuAbilities;
import net.satsu.ironman.ability.missile.HomingMissiles;
import net.satsu.ironman.block.SatsuBlocks;
import net.satsu.ironman.block.legacy.LegacyHolderData;
import net.satsu.ironman.client.SatsuClient;
import net.satsu.ironman.combat.CombatTracker;
import net.satsu.ironman.command.SatsuCommands;
import net.satsu.ironman.condition.SatsuConditions;
import net.satsu.ironman.effect.SatsuEffects;
import net.satsu.ironman.event.SatsuServerEvents;
import net.satsu.ironman.input.SuitKeyState;
import net.satsu.ironman.network.SatsuNetwork;
import net.satsu.ironman.sound.SatsuSounds;
import net.satsu.ironman.tick.ArmorSlotGuard;
import net.satsu.ironman.tick.HeatSync;
import net.satsu.ironman.tick.SentinelCleanup;
import net.threetag.palladium.event.PalladiumEvents;
import net.threetag.palladiumcore.forge.PalladiumCoreForge;

@Mod(SatsuIronMan.MOD_ID)
public final class SatsuIronMan {

    public static final String MOD_ID = "satsu_iron_man_addon";

    public SatsuIronMan() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        PalladiumCoreForge.registerModEventBus(MOD_ID, modBus);

        SatsuConditions.register();
        SatsuAbilities.register();
        SatsuNetwork.register();
        SatsuBlocks.register(modBus);
        SatsuSounds.register(modBus);
        SatsuEffects.register(modBus);
        PalladiumEvents.REGISTER_PROPERTY.register(SatsuProperties::register);

        MinecraftForge.EVENT_BUS.register(CombatTracker.class);
        MinecraftForge.EVENT_BUS.register(SuitKeyState.class);
        MinecraftForge.EVENT_BUS.register(ArmorSlotGuard.class);
        MinecraftForge.EVENT_BUS.register(HeatSync.class);
        MinecraftForge.EVENT_BUS.register(SentinelCleanup.class);
        MinecraftForge.EVENT_BUS.register(HomingMissiles.class);
        MinecraftForge.EVENT_BUS.register(LegacyHolderData.class);
        MinecraftForge.EVENT_BUS.register(CuriosSlotDurabilityAbility.class);
        MinecraftForge.EVENT_BUS.register(PreventDropAbility.class);
        MinecraftForge.EVENT_BUS.register(SatsuCommands.class);
        MinecraftForge.EVENT_BUS.register(SatsuServerEvents.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            SatsuClient.init(modBus);
        }
    }
}
