package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.Surface;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

public final class SoundBehaviours {
    private static final ThreadLocal<@Nullable ItemSounds> ITEM_IN_USE = new ThreadLocal<>();

    private SoundBehaviours() {
    }

    static Optional<Surface> mutatedSurface(BlockGetter level, BlockPos pos, BlockState state, Supplier<Surface> vanilla) {
        BlockSounds sounds = soundsAt(LevelDna.of(level), pos, state);
        return sounds.isUsualSurface() ? Optional.empty() : Optional.of(sounds.surface(vanilla.get()));
    }

    public static Optional<Utterance> noise(Level level, double x, double y, double z, SoundSource source, Utterance vanilla) {
        ItemSounds item = ITEM_IN_USE.get();
        if (item != null) {
            Optional<String> kind = NoiseFamily.kindOf(NoiseFamily.OF_ITEMS, vanilla.sound());
            if (kind.isPresent()) {
                return item.noise(kind.get(), vanilla);
            }
        }
        if (source != SoundSource.BLOCKS) {
            return Optional.of(vanilla);
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockSounds block = soundsAt(LevelDna.of(level), pos, level.getBlockState(pos));
        return block == BlockSounds.VANILLA
                ? Optional.of(vanilla)
                : NoiseFamily.kindOf(NoiseFamily.OF_BLOCKS, vanilla.sound()).map(kind -> block.noise(kind, vanilla)).orElse(Optional.of(vanilla));
    }

    public static Optional<Utterance> ofItem(ItemSound kind, LivingEntity user, ItemStack item, Utterance vanilla) {
        return soundsOf(user.level(), item).own(kind, vanilla);
    }

    public static Optional<Utterance> strike(LivingEntity attacker, Utterance vanilla) {
        return soundsOf(attacker.level(), attacker.getWeaponItem()).strike(vanilla);
    }

    public static <R> R whileUsing(ItemStack item, Level level, Supplier<R> work) {
        ItemSounds sounds = soundsOf(level, item);
        return sounds == ItemSounds.VANILLA && ITEM_IN_USE.get() == null ? work.get() : during(sounds, work);
    }

    public static void withoutItem(Runnable work) {
        during(null, () -> {
            work.run();
            return work;
        });
    }

    private static <R> R during(@Nullable ItemSounds sounds, Supplier<R> work) {
        ItemSounds before = ITEM_IN_USE.get();
        ITEM_IN_USE.set(sounds);
        try {
            return work.get();
        } finally {
            ITEM_IN_USE.set(before);
        }
    }

    private static BlockSounds soundsAt(LevelDna dna, BlockPos pos, BlockState state) {
        Version version = dna.versionAt(pos);
        return dna.sounds().of(dna.inventionsOf(version).materialOf(state.getBlock()), version);
    }

    private static ItemSounds soundsOf(Level level, ItemStack item) {
        LevelDna dna = LevelDna.of(level);
        Version version = ItemVersions.of(item);
        return dna.sounds().of(dna.inventionsOf(version).donorOf(item.getItem()), version);
    }
}
