package dev.oskrrr.backrooms.shared.game;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public final class Surfaces {
    private Surfaces() {
    }

    public static Surface of(BlockState state) {
        return of(state.getSoundType());
    }

    public static Surface of(LevelReader level, BlockState state) {
        return of(state);
    }

    public static Surface of(SoundType vanilla) {
        Map<SurfaceSound, SoundEvent> sounds = new EnumMap<>(SurfaceSound.class);
        sounds.put(SurfaceSound.BREAK, vanilla.getBreakSound());
        sounds.put(SurfaceSound.STEP, vanilla.getStepSound());
        sounds.put(SurfaceSound.PLACE, vanilla.getPlaceSound());
        sounds.put(SurfaceSound.HIT, vanilla.getHitSound());
        sounds.put(SurfaceSound.FALL, vanilla.getFallSound());
        sounds.values().removeIf(SoundEvents.EMPTY::equals);
        return new Surface(vanilla.getVolume(), vanilla.getPitch(), sounds);
    }

    public static SoundType toVanilla(Surface surface) {
        return new SoundType(
                surface.volume(), surface.pitch(),
                soundOf(surface, SurfaceSound.BREAK), soundOf(surface, SurfaceSound.STEP), soundOf(surface, SurfaceSound.PLACE),
                soundOf(surface, SurfaceSound.HIT), soundOf(surface, SurfaceSound.FALL));
    }

    private static SoundEvent soundOf(Surface surface, SurfaceSound kind) {
        return surface.sound(kind).orElse(SoundEvents.EMPTY);
    }

    public static boolean haveSameMaterial(BlockState first, BlockState second) {
        return first.getSoundType() == second.getSoundType();
    }

    public static List<UnaryOperator<BlockBehaviour.Properties>> commonMaterials() {
        return Stream.of(
                        SoundType.WOOD, SoundType.STONE, SoundType.METAL, SoundType.GLASS,
                        SoundType.WOOL, SoundType.GRASS, SoundType.SAND, SoundType.GRAVEL)
                .<UnaryOperator<BlockBehaviour.Properties>>map(sound -> properties -> properties.sound(sound))
                .toList();
    }
}
