package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.behaviours.OwnCode;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import dev.oskrrr.backrooms.features.behaviours.VanillaBehaviours;
import dev.oskrrr.backrooms.features.inventions.Inventable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record BehaviourGenes(Trigger trigger, ActionGenes<Block> genes) {
    static final List<BehaviourGenes> ALL = Arrays.stream(Trigger.values()).map(BehaviourGenes::of).toList();

    private static final Supplier<Species<Block>> SPECIES = Suppliers.memoize(BehaviourGenes::readVanilla);

    static Species<Block> species() {
        return SPECIES.get();
    }

    private static BehaviourGenes of(Trigger trigger) {
        return new BehaviourGenes(trigger, ActionGenes.of(
                "block." + trigger.name().toLowerCase(Locale.ROOT),
                BehaviourLibrary.actionsFor(trigger),
                block -> VanillaBehaviours.of(block, trigger),
                block -> OwnCode.of(block, trigger).map(Gene::codeOf).orElse((double) Gene.NOTHING),
                block -> BuiltInRegistries.BLOCK.getKey(block).toString()));
    }

    private static Species<Block> readVanilla() {
        Map<String, Block> blocks = BuiltInRegistries.BLOCK.entrySet().stream()
                .filter(entry -> canChangeBehaviour(entry.getValue()))
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        List<Gene<Block>> genes = ALL.stream().flatMap(pair -> Stream.of(pair.genes().action(), pair.genes().strength())).toList();
        return new Species<>(genes, blocks, BlockGenes::traits);
    }

    private static boolean canChangeBehaviour(Block block) {
        boolean isBreakable = BlockGenes.hardness(block) >= 0.0F;
        return isBreakable && !(block instanceof Inventable) && !LayerElements.isElement(block) && !block.defaultBlockState().isAir();
    }
}
