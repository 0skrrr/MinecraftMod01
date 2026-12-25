package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.SurfaceSound;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class BlockActions {
    private static final float ECHO_VOLUME = 1.0F;
    private static final float ECHO_PITCH = 0.8F;

    private BlockActions() {
    }

    static void crumble(Encounter encounter, double chance) {
        if (encounter.cause() instanceof Cause.OfBlock(_, BlockPos pos, BlockState state)
                && encounter.level() instanceof ServerLevel level
                && encounter.entity() instanceof Player player
                && player.mayBuild()
                && player.mayInteract(level, pos)
                && state.getDestroySpeed(level, pos) >= 0.0F
                && level.getRandom().nextDouble() < chance) {
            level.destroyBlock(pos, true, player);
        }
    }

    static void echo(Encounter encounter, double distance) {
        LivingEntity entity = encounter.entity();
        Vec3 behind = entity.position().subtract(Vec3.directionFromRotation(0.0F, entity.getYRot()).scale(distance));
        Surfaces.of(encounter.level(), encounter.cause().ground()).sound(SurfaceSound.STEP).ifPresent(footstep ->
                encounter.level().playSound(null, behind.x, behind.y, behind.z, footstep, SoundSource.BLOCKS, ECHO_VOLUME, ECHO_PITCH));
    }
}
