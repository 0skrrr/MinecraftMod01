package dev.oskrrr.backrooms.mixin.dna;

import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.WorldNotes;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void backrooms$loadBlockVersions(CallbackInfo callback) {
        ServerLevel level = (ServerLevel) (Object) this;
        LevelDna.of(level).keepNotesIn(WorldNotes.of(level.getServer()).in(level.dimension()));
    }
}
