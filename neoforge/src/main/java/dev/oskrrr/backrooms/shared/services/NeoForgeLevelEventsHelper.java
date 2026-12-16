package dev.oskrrr.backrooms.shared.services;

import dev.oskrrr.backrooms.shared.services.types.ILevelEventsHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

public class NeoForgeLevelEventsHelper implements ILevelEventsHelper {
    @Override
    public void afterLoad(MinecraftServer server, ServerLevel level) {
        server.markWorldsDirty();
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
    }

    @Override
    public void beforeUnload(MinecraftServer server, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new LevelEvent.Unload(level));
    }

    @Override
    public void afterUnload(MinecraftServer server) {
        server.markWorldsDirty();
    }
}
