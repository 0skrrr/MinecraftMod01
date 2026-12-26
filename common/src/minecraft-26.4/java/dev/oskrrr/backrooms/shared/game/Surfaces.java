package dev.oskrrr.backrooms.shared.game;

import com.google.common.base.Suppliers;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public final class Surfaces {
    private static final Supplier<HolderLookup.RegistryLookup<BlockSoundSet>> VANILLA = Suppliers.memoize(() -> new RegistrySetBuilder()
            .add(Registries.BLOCK_SOUND_SET, BlockSoundSets::bootstrap)
            .build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
            .lookupOrThrow(Registries.BLOCK_SOUND_SET));

    private Surfaces() {
    }

    public static Surface of(BlockState state) {
        return of(state.getSounds().flatMap(VANILLA.get()::get).map(Holder::value).orElse(BlockSoundSet.EMPTY));
    }

    public static Surface of(LevelReader level, BlockState state) {
        return of(state.getSounds(level));
    }

    public static Surface of(BlockSoundSet vanilla) {
        Map<SurfaceSound, SoundEvent> sounds = new EnumMap<>(SurfaceSound.class);
        vanilla.breakSound().ifPresent(sound -> sounds.put(SurfaceSound.BREAK, sound.value()));
        vanilla.stepSound().ifPresent(sound -> sounds.put(SurfaceSound.STEP, sound.value()));
        vanilla.placeSound().ifPresent(sound -> sounds.put(SurfaceSound.PLACE, sound.value()));
        vanilla.hitSound().ifPresent(sound -> sounds.put(SurfaceSound.HIT, sound.value()));
        vanilla.fallSound().ifPresent(sound -> sounds.put(SurfaceSound.FALL, sound.value()));
        return new Surface(vanilla.volume(), vanilla.pitch(), sounds);
    }

    public static BlockSoundSet toVanilla(Surface surface) {
        return new BlockSoundSet(
                surface.volume(), surface.pitch(),
                soundOf(surface, SurfaceSound.BREAK), soundOf(surface, SurfaceSound.STEP), soundOf(surface, SurfaceSound.PLACE),
                soundOf(surface, SurfaceSound.HIT), soundOf(surface, SurfaceSound.FALL));
    }

    private static Optional<Holder<SoundEvent>> soundOf(Surface surface, SurfaceSound kind) {
        return surface.sound(kind).map(BuiltInRegistries.SOUND_EVENT::wrapAsHolder);
    }

    public static boolean haveSameMaterial(BlockState first, BlockState second) {
        return first.getSounds().equals(second.getSounds());
    }

    public static List<UnaryOperator<BlockBehaviour.Properties>> commonMaterials() {
        return Stream.of(
                        BlockSoundSets.WOOD, BlockSoundSets.STONE, BlockSoundSets.METAL, BlockSoundSets.GLASS,
                        BlockSoundSets.WOOL, BlockSoundSets.GRASS, BlockSoundSets.SAND, BlockSoundSets.GRAVEL)
                .<UnaryOperator<BlockBehaviour.Properties>>map(sound -> properties -> properties.sound(sound))
                .toList();
    }
}
