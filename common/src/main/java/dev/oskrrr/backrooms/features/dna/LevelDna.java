package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import dev.oskrrr.backrooms.features.inventions.BlockInvention;
import dev.oskrrr.backrooms.features.inventions.LayerInventions;
import dev.oskrrr.backrooms.features.layers.LayerKeys;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class LevelDna {
    public static final LevelDna VANILLA = new LevelDna(Layers.OVERWORLD, 0L, RegistryAccess.EMPTY);

    private static final int REMEMBERED_VERSIONS = 256;

    private final int layer;
    private final long seed;
    private final Version ordinary;
    private final Supplier<MutationEngine<Block>> blockEngine;
    private final Supplier<LayerBlocks> ordinaryBlocks;
    private final Supplier<MutationEngine<Block>> behaviourEngine;
    private final Supplier<LayerBehaviours> ordinaryBehaviours;
    private final Supplier<MutationEngine<Block>> fireEngine;
    private final Supplier<MutationEngine<Fluid>> fluidEngine;
    private final Supplier<LayerElements> ordinaryElements;
    private final Supplier<MutationEngine<EntityType<?>>> creatureEngine;
    private final Supplier<LayerCreatures> ordinaryCreatures;
    private final Imagination imagination;
    private final Supplier<LayerItems> items;
    private final Supplier<WorldRules> worldRules;
    private final SoundDna sounds;
    private final LampDna lampDna;
    private final Lamps lamps = new Lamps(this);
    private final LoadingCache<Version, LayerBlocks> broughtBlocks = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::blocksOf));
    private final LoadingCache<Version, LayerBehaviours> broughtBehaviours = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::behavioursOf));
    private final LoadingCache<Version, LayerElements> broughtElements = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::mutatedElements));
    private final LoadingCache<Version, LayerCreatures> broughtCreatures = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::mutatedCreatures));
    private final LoadingCache<Version, LayerInventions> inventions = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::imagined));
    private final NoteChanges changes = new NoteChanges();
    private volatile BlockNotes notes = new BlockNotes();
    private @Nullable TradeVersions trades;
    private @Nullable GiftVersions gifts;

    private LevelDna(int layer, long seed, HolderLookup.Provider registries) {
        this.layer = layer;
        this.seed = seed;
        this.ordinary = Version.ordinary(layer);
        this.blockEngine = Suppliers.memoize(() -> engine(BlockGenes.species(), seed));
        this.ordinaryBlocks = Suppliers.memoize(() -> blocksOf(ordinary));
        this.behaviourEngine = Suppliers.memoize(() -> engine(BehaviourGenes.species(), seed));
        this.ordinaryBehaviours = Suppliers.memoize(() -> behavioursOf(ordinary));
        this.fireEngine = Suppliers.memoize(() -> engine(FireGenes.species(), seed));
        this.fluidEngine = Suppliers.memoize(() -> engine(FluidGenes.species(), seed));
        this.ordinaryElements = Suppliers.memoize(() -> mutatedElements(ordinary));
        this.creatureEngine = Suppliers.memoize(() -> engine(CreatureGenes.vanilla().species(), seed));
        this.ordinaryCreatures = Suppliers.memoize(() -> mutatedCreatures(ordinary));
        this.imagination = new Imagination(seed);
        this.items = Suppliers.memoize(() -> new LayerItems(layer, engine(ItemGenes.readVanilla(), seed), ItemVersions.TYPE.get(), this::inventionsOf));
        this.sounds = new SoundDna(seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
        this.lampDna = new LampDna(seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
        this.worldRules = Suppliers.memoize(() -> worldRulesOf(PlaceGenes.readVanilla(registries)));
    }

    public static LevelDna create(ResourceKey<Level> dimension, long seed, HolderLookup.Provider registries) {
        return new LevelDna(LayerKeys.numberOf(dimension).orElse(Layers.OVERWORLD), seed, registries);
    }

    public static LevelDna of(BlockGetter blocks) {
        return blocks instanceof DnaSource source ? source.backrooms$dna() : VANILLA;
    }

    public boolean isMutated() {
        return layer != Layers.OVERWORLD;
    }

    public LayerBlocks blocksAt(BlockPos pos) {
        Version note = notes.at(pos);
        return note == null ? ordinaryBlocks.get() : broughtBlocks.getUnchecked(note);
    }

    public int lightEmissionAt(BlockPos pos, BlockState state, int vanilla) {
        return lamps.isDark(pos) ? 0 : blocksAt(pos).lightEmission(state, vanilla);
    }

    LayerBehaviours behavioursAt(BlockPos pos) {
        Version note = notes.at(pos);
        return note == null ? ordinaryBehaviours.get() : broughtBehaviours.getUnchecked(note);
    }

    LayerElements elementsAt(BlockPos pos, BlockState state) {
        return elementsOf(contentVersionAt(pos, state));
    }

    LayerElements elementsOf(Version version) {
        return version.equals(ordinary) ? ordinaryElements.get() : broughtElements.getUnchecked(version);
    }

    LayerCreatures creaturesOf(Version version) {
        return version.equals(ordinary) ? ordinaryCreatures.get() : broughtCreatures.getUnchecked(version);
    }

    public LayerInventions inventionsOf(Version version) {
        return version.equals(Version.VANILLA) ? LayerInventions.NONE : inventions.getUnchecked(version);
    }

    public Version contentVersionAt(BlockPos pos, BlockState state) {
        return LayerElements.isWaterlogged(state) ? ordinary : versionAt(pos);
    }

    public Version versionAt(BlockPos pos) {
        Version note = notes.at(pos);
        return note == null ? ordinary : note;
    }

    public @Nullable Version noteForDropsAt(BlockPos pos) {
        Version note = notes.at(pos);
        return note == null ? changes.forgottenAt(pos) : note;
    }

    public ItemStack inventionAt(BlockPos pos, Block invented) {
        Version note = noteForDropsAt(pos);
        return items().withVersion(new ItemStack(invented), note == null ? ordinary : note);
    }

    public boolean hasNotesIn(ChunkPos chunk) {
        return !notes.in(chunk).isEmpty();
    }

    public Predicate<BlockState> glowsSomewhereIn(ChunkPos chunk) {
        List<LayerBlocks> versions = Stream.concat(
                Stream.of(ordinaryBlocks.get()),
                notes.versionsIn(chunk).stream().map(broughtBlocks::getUnchecked)).toList();
        return state -> versions.stream().anyMatch(blocks -> blocks.lightEmission(state, state.getLightEmission()) != 0);
    }

    WorldRules worldRules() {
        return isMutated() ? worldRules.get() : WorldRules.VANILLA;
    }

    SoundDna sounds() {
        return sounds;
    }

    public Lamps lamps() {
        return lamps;
    }

    LampHabits lampHabitsAt(BlockPos pos, BlockState state) {
        Version version = versionAt(pos);
        BlockInvention invention = inventionsOf(version).blocks().get(state.getBlock());
        return lampDna.of(invention == null ? state.getBlock() : invention.material(), version);
    }

    public LayerItems items() {
        return items.get();
    }

    TradeVersions trades(HolderLookup.Provider registries) {
        if (trades == null) {
            trades = new TradeVersions(registries, seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
        }
        return trades;
    }

    GiftVersions gifts(HolderLookup.Provider registries, HolderLookup.RegistryLookup<LootTable> tables) {
        if (gifts == null || !gifts.wereReadFrom(tables)) {
            gifts = new GiftVersions(registries, tables, seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
        }
        return gifts;
    }

    public void keepNotesIn(BlockNotes savedNotes) {
        notes = savedNotes;
    }

    public long seed() {
        return seed;
    }

    public Version ordinary() {
        return ordinary;
    }

    BlockNotes notes() {
        return notes;
    }

    NoteChanges changes() {
        return changes;
    }

    private LayerInventions imagined(Version version) {
        return LayerInventions.of(version, imagination);
    }

    private LayerBlocks blocksOf(Version version) {
        return version.equals(Version.VANILLA)
                ? LayerBlocks.VANILLA
                : LayerBlocks.of(BlockGenes.species(), blockEngine.get().dnaOf(version), inventionsOf(version).blocks());
    }

    private LayerBehaviours behavioursOf(Version version) {
        return version.equals(Version.VANILLA)
                ? LayerBehaviours.VANILLA
                : LayerBehaviours.of(BehaviourGenes.species(), behaviourEngine.get().dnaOf(version), inventionsOf(version).blocks());
    }

    private LayerElements mutatedElements(Version version) {
        return version.equals(Version.VANILLA)
                ? LayerElements.VANILLA
                : LayerElements.of(version, fireEngine.get().dnaOf(version), fluidEngine.get().dnaOf(version));
    }

    private LayerCreatures mutatedCreatures(Version version) {
        return version.equals(Version.VANILLA)
                ? LayerCreatures.VANILLA
                : LayerCreatures.of(CreatureGenes.vanilla(), version.layers(), creatureEngine.get().dnaOf(version), inventionsOf(version).creatures());
    }

    private WorldRules worldRulesOf(PlaceGenes places) {
        return places.layer() == null ? WorldRules.VANILLA : WorldRules.of(places, engine(places.species(), seed).dnaOf(ordinary));
    }

    private static <T> MutationEngine<T> engine(Species<T> species, long seed) {
        return new MutationEngine<>(species, seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }
}
