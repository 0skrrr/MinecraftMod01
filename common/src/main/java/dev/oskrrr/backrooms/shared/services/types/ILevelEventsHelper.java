package dev.oskrrr.backrooms.shared.services.types;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public interface ILevelEventsHelper {
    void afterLoad(MinecraftServer server, ServerLevel level);

    void beforeUnload(MinecraftServer server, ServerLevel level);

    void afterUnload(MinecraftServer server);
}
