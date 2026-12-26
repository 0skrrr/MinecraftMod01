package dev.oskrrr.backrooms.shared.game;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ByName {
    private ByName() {
    }

    public static Block block(String name) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.withDefaultNamespace(name)).orElseThrow();
    }

    public static Item item(String name) {
        return BuiltInRegistries.ITEM.getOptional(Identifier.withDefaultNamespace(name)).orElseThrow();
    }

    public static SoundEvent sound(String name) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.withDefaultNamespace(name)).orElseThrow();
    }
}
