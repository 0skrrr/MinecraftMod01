package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.behaviours.Action;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class FluidGenes {
    static final Gene<Fluid> DELAY = Gene.whole("fluid.delay", 2, 60, waterOrLava(5, 30)).neverBorrowed();
    static final Gene<Fluid> DROP_OFF = Gene.whole("fluid.drop_off", 1, 4, waterOrLava(1, 2)).neverBorrowed();
    static final Gene<Fluid> SIGHT = Gene.whole("fluid.sight", 1, 4, waterOrLava(4, 2)).neverBorrowed();
    static final Gene<Fluid> MAKES_SOURCES = Gene.choice("fluid.makes_sources", 2, waterOrLava(1, 0)).neverBorrowed();
    static final Gene<Fluid> SOURCE_REACTION = reaction("fluid.source_reaction");
    static final Gene<Fluid> FLOW_REACTION = reaction("fluid.flow_reaction");
    static final Gene<Fluid> FALL_REACTION = reaction("fluid.fall_reaction");
    static final ActionGenes<Fluid> TOUCH = ActionGenes.of(
            "fluid.touch", BehaviourLibrary.actionsInFluid(), _ -> Optional.empty(),
            waterOrLava(Gene.NOTHING, ActionGenes.valueOf(BehaviourLibrary.actionsInFluid(), Action.IGNITE)), FluidGenes::idOf);

    private static final List<Gene<Fluid>> ALL = List.of(
            DELAY, DROP_OFF, SIGHT, MAKES_SOURCES, SOURCE_REACTION, FLOW_REACTION, FALL_REACTION, TOUCH.action(), TOUCH.strength());

    private static final Supplier<Species<Fluid>> SPECIES = Suppliers.memoize(() -> new Species<>(
            ALL, Stream.of(Fluids.WATER, Fluids.LAVA).collect(Collectors.toMap(FluidGenes::idOf, Function.identity()))));

    private FluidGenes() {
    }

    static Species<Fluid> species() {
        return SPECIES.get();
    }

    static Map<Fluid, FluidRules> rulesIn(Dna<Fluid> dna) {
        Dna<Fluid> vanilla = new Dna<>(species(), species().vanilla());
        return species().things().stream().collect(Collectors.toMap(Function.identity(), fluid -> FluidRules.of(fluid, vanilla, dna)));
    }

    private static Gene<Fluid> reaction(String name) {
        return Gene.fromLibrary(name, BehaviourLibrary.leftovers().size(), waterOrLava(Gene.ABSENT, Gene.AS_USUAL));
    }

    private static ToDoubleFunction<Fluid> waterOrLava(double water, double lava) {
        return fluid -> fluid == Fluids.LAVA ? lava : water;
    }

    private static String idOf(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid).toString();
    }
}
