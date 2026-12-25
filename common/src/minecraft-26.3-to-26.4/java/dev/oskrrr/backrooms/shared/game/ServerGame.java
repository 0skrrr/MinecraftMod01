package dev.oskrrr.backrooms.shared.game;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public final class ServerGame {
    private ServerGame() {
    }

    public static StructureTemplateManager templatesOf(MinecraftServer server) {
        return server.getStructureTemplateManager();
    }
}
