package dev.oskrrr.backrooms.shared.game.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;

public final class ClientGame {
    private ClientGame() {
    }

    public static BlockPos eyeOf(Minecraft minecraft) {
        return minecraft.gameRenderer.mainCamera().blockPosition();
    }

    public static void redrawWorld(Minecraft minecraft) {
        minecraft.levelExtractor.allChanged();
    }

    public static @Nullable IoSupplier<InputStream> vanillaResource(Minecraft minecraft, Identifier resource) {
        return minecraft.getVanillaPackResources().fullResources().getResource(PackType.CLIENT_RESOURCES, resource);
    }
}
