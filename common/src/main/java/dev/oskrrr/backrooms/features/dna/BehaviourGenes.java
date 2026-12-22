package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import dev.oskrrr.backrooms.features.behaviours.VanillaBehaviours;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.LiquidBlock;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record BehaviourGenes(Trigger trigger, Gene<Block> action, Gene<Block> strength) {
    static final List<BehaviourGenes> ALL = Arrays.stream(Trigger.values()).map(BehaviourGenes::of).toList();

    private static final Supplier<Species<Block>> SPECIES = Suppliers.memoize(BehaviourGenes::readVanilla);

    static Species<Block> species() {
        return SPECIES.get();
    }

    static Action actionOf(Trigger trigger, double value) {
        return value == Gene.NOTHING ? Action.NOTHING : BehaviourLibrary.actionsFor(trigger).get((int) value - Gene.NOTHING - 1);
    }

    private static BehaviourGenes of(Trigger trigger) {
        String name = "block." + trigger.name().toLowerCase(Locale.ROOT);
        String strengthName = name + ".strength";
        long strengthHash = DnaRandom.hash(strengthName);
        return new BehaviourGenes(
                trigger,
                Gene.fromLibrary(name + ".action", BehaviourLibrary.actionsFor(trigger).size(), block -> vanillaAction(block, trigger)),
                Gene.decimal(strengthName, 0.0, 1.0, block -> vanillaStrength(block, trigger, strengthHash)));
    }

    private static double vanillaAction(Block block, Trigger trigger) {
        return VanillaBehaviours.of(block, trigger)
                .map(behaviour -> Gene.NOTHING + 1 + BehaviourLibrary.actionsFor(trigger).indexOf(behaviour.action()))
                .orElse(Gene.AS_USUAL);
    }

    private static double vanillaStrength(Block block, Trigger trigger, long strengthHash) {
        return VanillaBehaviours.of(block, trigger)
                .filter(behaviour -> behaviour.action().hasSetting())
                .map(Behaviour::strength)
                .orElseGet(() -> sleepingStrength(block, strengthHash));
    }

    private static double sleepingStrength(Block block, long strengthHash) {
        String id = BuiltInRegistries.BLOCK.getKey(block).toString();
        return DnaRandom.toUnit(DnaRandom.combine(strengthHash, DnaRandom.hash(id)));
    }

    private static Species<Block> readVanilla() {
        Map<String, Block> blocks = BuiltInRegistries.BLOCK.entrySet().stream()
                .filter(entry -> canChangeBehaviour(entry.getValue()))
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        List<Gene<Block>> genes = ALL.stream().flatMap(pair -> Stream.of(pair.action(), pair.strength())).toList();
        return new Species<>(genes, blocks);
    }

    private static boolean canChangeBehaviour(Block block) {
        boolean isBreakable = BlockGenes.hardness(block) >= 0.0F;
        boolean isFireOrFluid = block instanceof BaseFireBlock || block instanceof LiquidBlock || block instanceof BubbleColumnBlock;
        return isBreakable && !isFireOrFluid && !block.defaultBlockState().isAir();
    }
}
