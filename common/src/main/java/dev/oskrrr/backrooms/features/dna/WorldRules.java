package dev.oskrrr.backrooms.features.dna;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;

import java.util.function.DoubleConsumer;

record WorldRules(
        double gravity,
        double landing,
        double appetite,
        double healing,
        double breath,
        Air air,
        double pitch,
        double earshot,
        EnvironmentAttributeMap surroundings
) {
    static final WorldRules VANILLA = new WorldRules(1.0, 1.0, 1.0, 1.0, 1.0, Air.AS_USUAL, 1.0, 1.0, EnvironmentAttributeMap.EMPTY);

    private static final double YES = 1.0;
    private static final float TORCH_HUE = 0.11F;
    private static final float TORCH_SATURATION = 0.8F;

    static WorldRules of(PlaceGenes genes, Dna<Place> dna) {
        Place layer = genes.layer();
        return new WorldRules(
                dna.valueOf(layer, PlaceGenes.GRAVITY),
                dna.valueOf(layer, PlaceGenes.LANDING),
                dna.valueOf(layer, PlaceGenes.APPETITE),
                dna.valueOf(layer, PlaceGenes.HEALING),
                dna.valueOf(layer, PlaceGenes.BREATH),
                Air.values()[(int) dna.valueOf(layer, PlaceGenes.AIR)],
                Math.pow(2.0, dna.valueOf(layer, PlaceGenes.PITCH)),
                dna.valueOf(layer, PlaceGenes.EARSHOT),
                surroundingsOf(genes, dna));
    }

    private static EnvironmentAttributeMap surroundingsOf(PlaceGenes genes, Dna<Place> dna) {
        Dna<Place> vanilla = new Dna<>(genes.species(), genes.species().vanilla());
        EnvironmentAttributeMap.Builder changed = EnvironmentAttributeMap.builder();
        ifChanged(genes, vanilla, dna, PlaceGenes.GLOW, colour -> changed.set(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, opaque(colour)));
        ifChanged(genes, vanilla, dna, PlaceGenes.TORCH_HUE, shift -> changed.set(EnvironmentAttributes.BLOCK_LIGHT_TINT, torchlight(shift)));
        ifChanged(genes, vanilla, dna, PlaceGenes.FOG, colour -> changed.set(EnvironmentAttributes.FOG_COLOR, opaque(colour)));
        ifChanged(genes, vanilla, dna, PlaceGenes.CLARITY, clarity -> changed.set(EnvironmentAttributes.FOG_END_DISTANCE, (float) Math.pow(2.0, clarity)));
        ifChanged(genes, vanilla, dna, PlaceGenes.DRIES_WATER, value -> changed.set(EnvironmentAttributes.WATER_EVAPORATES, value == YES));
        ifChanged(genes, vanilla, dna, PlaceGenes.RUSHES_LAVA, value -> changed.set(EnvironmentAttributes.FAST_LAVA, value == YES));
        ifChanged(genes, vanilla, dna, PlaceGenes.TURNS_PIGLINS, value -> changed.set(EnvironmentAttributes.PIGLINS_ZOMBIFY, value == YES));
        ifChanged(genes, vanilla, dna, genes.ambience(), value -> changed.set(
                EnvironmentAttributes.AMBIENT_SOUNDS, Gene.pieceOf(genes.ambiences(), value).orElse(AmbientSounds.EMPTY)));
        return changed.build();
    }

    private static void ifChanged(PlaceGenes genes, Dna<Place> vanilla, Dna<Place> dna, Gene<Place> gene, DoubleConsumer change) {
        dna.changedFrom(vanilla, genes.layer(), gene).ifPresent(change);
    }

    private static int opaque(double colour) {
        return ARGB.opaque((int) colour);
    }

    private static int torchlight(double shift) {
        return ARGB.opaque(Mth.hsvToRgb(Mth.frac(TORCH_HUE + (float) shift), TORCH_SATURATION, 1.0F));
    }
}
