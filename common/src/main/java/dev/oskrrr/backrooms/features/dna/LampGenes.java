package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class LampGenes {
    static final List<DyeColor> COLOURS = List.of(
            DyeColor.ORANGE, DyeColor.MAGENTA, DyeColor.LIGHT_BLUE, DyeColor.YELLOW, DyeColor.LIME, DyeColor.PINK,
            DyeColor.CYAN, DyeColor.PURPLE, DyeColor.BLUE, DyeColor.BROWN, DyeColor.GREEN, DyeColor.RED);

    static final Gene<Block> COLOUR = habit("block.light.colour", COLOURS.size(), 0.1);
    static final Gene<Block> FLICKER = habit("block.light.flicker", Flicker.LIBRARY.size(), 0.3);
    static final Gene<Block> TIME = habit("block.light.time", ShiningTime.LIBRARY.size(), 0.5);

    private static final Supplier<Species<Block>> SPECIES = Suppliers.memoize(LampGenes::readVanilla);

    private LampGenes() {
    }

    static Species<Block> species() {
        return SPECIES.get();
    }

    private static Species<Block> readVanilla() {
        Map<String, Block> lamps = BuiltInRegistries.BLOCK.entrySet().stream()
                .filter(entry -> isLamp(entry.getValue()))
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        return new Species<>(List.of(COLOUR, FLICKER, TIME), lamps, lamp -> List.of(lamp.getClass().getName()));
    }

    private static boolean isLamp(Block block) {
        return BlockGenes.brightestLight(block) > 0 && !LayerElements.isElement(block);
    }

    private static Gene<Block> habit(String name, int pieces, double chanceOfNothing) {
        return Gene.<Block>fromLibrary(name, pieces, _ -> Gene.AS_USUAL, lamp -> Gene.codeOf(lamp.getClass().getName())).imaginedAsNothing(chanceOfNothing);
    }
}
