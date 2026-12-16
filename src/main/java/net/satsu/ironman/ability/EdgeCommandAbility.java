package net.satsu.ironman.ability;

import net.minecraft.commands.CommandFunction;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.power.ability.CommandAbility;

// Same as palladium:command, but an empty "commands" list costs nothing. Palladium still builds a
// command source and runs an empty function every tick, and most suit abilities only use the
// first/last tick commands.
public class EdgeCommandAbility extends CommandAbility {

    @Override
    public void tick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (enabled && hasTickCommands(entity, entry)) {
            super.tick(entity, entry, holder, enabled);
        }
    }

    private static boolean hasTickCommands(LivingEntity entity, AbilityInstance entry) {
        var server = entity.level().getServer();
        var commands = entry.getProperty(COMMANDS);
        if (server == null || commands == null) {
            return false;
        }
        CommandFunction function = commands.getCommandFunction(server);
        return function != null && function.getEntries().length > 0;
    }

    @Override
    public String getDocumentationDescription() {
        return "Runs commands like palladium:command, skipping the per-tick call when \"commands\" is empty.";
    }
}
