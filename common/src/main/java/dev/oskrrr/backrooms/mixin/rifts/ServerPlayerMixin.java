package dev.oskrrr.backrooms.mixin.rifts;

import dev.oskrrr.backrooms.features.rifts.RiftTraveller;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin implements RiftTraveller {
    @Unique
    private boolean backrooms$hasLeftArrivalRift;

    @Override
    public boolean backrooms$hasLeftArrivalRift() {
        return backrooms$hasLeftArrivalRift;
    }

    @Override
    public void backrooms$setLeftArrivalRift(boolean hasLeft) {
        backrooms$hasLeftArrivalRift = hasLeft;
    }
}
