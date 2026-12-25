package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.Set;

public final class WorldSounds {
    private static final Set<SoundSource> FROM_OUTSIDE_THE_WORLD = Set.of(SoundSource.MASTER, SoundSource.MUSIC, SoundSource.VOICE, SoundSource.UI);
    private static final float LOWEST_PITCH = 0.5F;
    private static final float HIGHEST_PITCH = 2.0F;

    private WorldSounds() {
    }

    public static float pitch(SoundInstance sound, float vanilla) {
        ClientLevel level = Minecraft.getInstance().level;
        return isInWorld(sound, level) ? Math.clamp(WorldBehaviours.pitch(level, vanilla), LOWEST_PITCH, HIGHEST_PITCH) : vanilla;
    }

    public static int earshot(SoundInstance sound, int vanilla) {
        ClientLevel level = Minecraft.getInstance().level;
        return isInWorld(sound, level) ? Math.max(Math.round(WorldBehaviours.earshot(level, vanilla)), 1) : vanilla;
    }

    private static boolean isInWorld(SoundInstance sound, ClientLevel level) {
        return level != null && !FROM_OUTSIDE_THE_WORLD.contains(sound.getSource());
    }
}
