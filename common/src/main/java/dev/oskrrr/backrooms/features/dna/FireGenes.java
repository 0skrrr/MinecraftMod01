package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class FireGenes {
    static final int VANILLA_DELAY = 30;

    static final Gene<Block> DELAY = Gene.whole("fire.delay", 10, 90, onlySpreading(VANILLA_DELAY)).neverBorrowed();
    static final Gene<Block> SPREAD_DOUBLINGS = Gene.decimal("fire.spread", -2.0, 2.0, onlySpreading(0.0)).neverBorrowed();
    static final Gene<Block> APPETITE_DOUBLINGS = Gene.decimal("fire.appetite", -2.0, 2.0, onlySpreading(0.0)).neverBorrowed();
    static final Gene<Block> FUEL = Gene.fromLibrary("fire.fuel", BehaviourLibrary.fuels().size(), onlySpreading(Gene.AS_USUAL));
    static final Gene<Block> LEFTOVER = Gene.fromLibrary("fire.leftover", BehaviourLibrary.leftovers().size(), onlySpreading(Gene.AS_USUAL));
    static final Gene<Block> WATERPROOF = Gene.<Block>choice("fire.waterproof", 2, _ -> 0.0).neverBorrowed();
    static final ActionGenes<Block> TOUCH = ActionGenes.of(
            "fire.touch", BehaviourLibrary.actionsInFire(), _ -> Optional.empty(), FireGenes::idOf);

    private static final List<Gene<Block>> ALL = List.of(
            DELAY, SPREAD_DOUBLINGS, APPETITE_DOUBLINGS, FUEL, LEFTOVER, WATERPROOF, TOUCH.action(), TOUCH.strength());

    private static final Supplier<Species<Block>> SPECIES = Suppliers.memoize(() -> new Species<>(
            ALL, Stream.of(Blocks.FIRE, Blocks.SOUL_FIRE).collect(Collectors.toMap(FireGenes::idOf, Function.identity()))));

    private FireGenes() {
    }

    static Species<Block> species() {
        return SPECIES.get();
    }

    static Map<Block, FireRules> rulesIn(Dna<Block> dna) {
        Dna<Block> vanilla = new Dna<>(species(), species().vanilla());
        return species().things().stream().collect(Collectors.toMap(Function.identity(), fire -> FireRules.of(fire, vanilla, dna)));
    }

    private static ToDoubleFunction<Block> onlySpreading(double vanilla) {
        return fire -> fire == Blocks.FIRE ? vanilla : Gene.ABSENT;
    }

    private static String idOf(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }
}
