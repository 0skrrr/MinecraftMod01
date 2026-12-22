package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WorldNotes extends SavedData {
    static final Codec<WorldNotes> CODEC = SavedLevel.CODEC.listOf()
            .fieldOf("levels")
            .codec()
            .xmap(WorldNotes::new, WorldNotes::savedLevels);

    private static final SavedDataType<WorldNotes> TYPE = new SavedDataType<>(
            Constants.id("block_versions"), () -> new WorldNotes(List.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<ResourceKey<Level>, BlockNotes> byDimension = new ConcurrentHashMap<>();

    WorldNotes(List<SavedLevel> levels) {
        levels.forEach(level -> byDimension.put(level.dimension(), level.notes()));
    }

    public static WorldNotes of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public BlockNotes in(ResourceKey<Level> dimension) {
        return byDimension.computeIfAbsent(dimension, _ -> new BlockNotes());
    }

    private List<SavedLevel> savedLevels() {
        return byDimension.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new SavedLevel(entry.getKey(), entry.getValue()))
                .toList();
    }

    record SavedLevel(ResourceKey<Level> dimension, BlockNotes notes) {
        private static final Codec<SavedLevel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(SavedLevel::dimension),
                BlockNotes.CODEC.fieldOf("chunks").forGetter(SavedLevel::notes)
        ).apply(instance, SavedLevel::new));
    }
}
