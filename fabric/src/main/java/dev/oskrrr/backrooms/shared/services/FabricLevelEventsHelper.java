package dev.oskrrr.backrooms.shared.services;

import dev.oskrrr.backrooms.shared.services.types.ILevelEventsHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public class FabricLevelEventsHelper implements ILevelEventsHelper {
    @Override
    public void afterLoad(MinecraftServer server, ServerLevel level) {
        ServerLevelEvents.LOAD.invoker().onLevelLoad(server, level);
    }

    @Override
    public void beforeUnload(MinecraftServer server, ServerLevel level) {
        ServerLevelEvents.UNLOAD.invoker().onLevelUnload(server, level);
    }

    @Override
    public void afterUnload(MinecraftServer server) {
    }
}
