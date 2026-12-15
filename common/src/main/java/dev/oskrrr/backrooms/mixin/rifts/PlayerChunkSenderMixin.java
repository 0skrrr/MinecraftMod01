package dev.oskrrr.backrooms.mixin.rifts;

import dev.oskrrr.backrooms.features.rifts.RiftSync;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerChunkSender.class)
public class PlayerChunkSenderMixin {
    @Inject(method = "sendChunk", at = @At("TAIL"))
    private static void backrooms$sendRifts(ServerGamePacketListenerImpl connection, ServerLevel level, LevelChunk chunk, CallbackInfo callback) {
        RiftSync.sendChunk(connection.player, level, chunk.getPos());
    }
}
