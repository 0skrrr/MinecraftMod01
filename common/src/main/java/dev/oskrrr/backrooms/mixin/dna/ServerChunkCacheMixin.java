package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.NoteSync;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
public class ServerChunkCacheMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "broadcastChangedChunks", at = @At("HEAD"))
    private void backrooms$sendVersionsBeforeBlocks(CallbackInfo callback) {
        NoteSync.sendChanges(level);
    }
}
