package net.satsu.ironman.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;

public final class CommandRunner {

    private CommandRunner() {
    }

    // The scripts ran these with the player's own permission level, so they silently failed for anyone
    // who wasn't an operator. Palladium's command abilities use level 2, and so does this.
    public static void runAs(Entity entity, String command) {
        MinecraftServer server = entity.getServer();
        if (server != null) {
            server.getCommands().performPrefixedCommand(entity.createCommandSourceStack().withSuppressedOutput().withPermission(2), command);
        }
    }
}
