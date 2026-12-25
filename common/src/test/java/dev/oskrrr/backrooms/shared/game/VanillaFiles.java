package dev.oskrrr.backrooms.shared.game;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.util.StrictJsonParser;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class VanillaFiles {
    private VanillaFiles() {
    }

    public static MultiPackResourceManager all() {
        return new MultiPackResourceManager(PackType.SERVER_DATA, List.of(VanillaRegistryData.pack()));
    }

    public static <T> Map<Identifier, T> read(FileToIdConverter folder, DynamicOps<JsonElement> ops, Codec<T> codec) {
        Map<Identifier, T> read = new TreeMap<>();
        folder.listMatchingResources(all()).forEach((file, resource) -> {
            try (Reader reader = resource.openAsReader()) {
                codec.parse(ops, StrictJsonParser.parse(reader)).ifSuccess(value -> read.put(folder.fileToId(file), value));
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        });
        return read;
    }
}
