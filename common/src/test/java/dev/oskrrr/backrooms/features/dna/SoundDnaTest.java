package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.game.ByName;
import dev.oskrrr.backrooms.shared.game.Surface;
import dev.oskrrr.backrooms.shared.game.SurfaceSound;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoundDnaTest {
    private static final double ALWAYS = 1.0;
    private static final float PITCH = 1.0F;

    private static ItemSoundGenes itemGenes;
    private static Surface wood;

    @BeforeAll
    static void startMinecraft() {
        VanillaData.registries();
        itemGenes = ItemSoundGenes.readVanilla();
        wood = Surfaces.of(Blocks.OAK_PLANKS.defaultBlockState());
    }

    private static <T> Dna<T> vanilla(Species<T> species) {
        return new Dna<>(species, species.vanilla());
    }

    private static <T> Dna<T> with(Species<T> species, T thing, Gene<T> gene, double value) {
        double[] values = species.vanilla().clone();
        values[species.slot(species.indexOf(thing), species.indexOf(gene))] = value;
        return new Dna<>(species, values);
    }

    private static BlockSounds blockWith(Block block, Gene<Block> gene, double value) {
        BlockSoundGenes genes = BlockSoundGenes.vanilla();
        return BlockSounds.of(block, genes, vanilla(genes.species()), with(genes.species(), block, gene, value));
    }

    private static ItemSounds itemWith(Item item, Gene<Item> gene, double value) {
        return ItemSounds.of(item, itemGenes, vanilla(itemGenes.species()), with(itemGenes.species(), item, gene, value));
    }

    private static double familyOf(List<NoiseFamily> families, String name) {
        return Gene.valueOfPiece(families.stream().map(NoiseFamily::name).toList().indexOf(name));
    }

    private static Utterance utterance(SoundEvent sound) {
        return new Utterance(sound, PITCH);
    }

    @Test
    void untouchedThingsSoundAsUsual() {
        BlockSoundGenes blocks = BlockSoundGenes.vanilla();
        Dna<Block> blockDna = vanilla(blocks.species());
        blocks.species().things().forEach(block -> assertEquals(BlockSounds.VANILLA, BlockSounds.of(block, blocks, blockDna, blockDna)));
        Dna<Item> itemDna = vanilla(itemGenes.species());
        itemGenes.species().things().forEach(item -> assertEquals(ItemSounds.VANILLA, ItemSounds.of(item, itemGenes, itemDna, itemDna)));
        assertTrue(BlockSounds.VANILLA.isUsualSurface());
        assertEquals(wood, BlockSounds.VANILLA.surface(wood));
    }

    @Test
    void everySoundOfABlockCanBeLostAlone() {
        BlockSoundGenes genes = BlockSoundGenes.vanilla();
        SoundEvent glassStep = ByName.sound("block.glass.step");
        double glass = genes.libraries().get(SurfaceSound.STEP).valueOf(glassStep);
        Surface planks = blockWith(Blocks.OAK_PLANKS, genes.surface().get(SurfaceSound.STEP), glass).surface(wood);
        assertEquals(Optional.of(glassStep), planks.sound(SurfaceSound.STEP));
        assertEquals(Optional.of(ByName.sound("block.wood.break")), planks.sound(SurfaceSound.BREAK));
        Surface silent = blockWith(Blocks.OAK_PLANKS, genes.surface().get(SurfaceSound.BREAK), Gene.NOTHING).surface(wood);
        assertEquals(Optional.empty(), silent.sound(SurfaceSound.BREAK));
    }

    @Test
    void pitchChangesTheWholeBlock() {
        BlockSounds low = blockWith(Blocks.OAK_DOOR, BlockSoundGenes.PITCH, -1.0);
        assertEquals(0.5F, low.surface(wood).pitch());
        assertEquals(Optional.of(new Utterance(SoundEvents.WOODEN_DOOR_OPEN, 0.5F)), low.noise("open", utterance(SoundEvents.WOODEN_DOOR_OPEN)));
    }

    @Test
    void doorsCanCreakLikeChests() {
        BlockSoundGenes genes = BlockSoundGenes.vanilla();
        BlockSounds door = blockWith(Blocks.OAK_DOOR, genes.noise(), familyOf(genes.families(), "minecraft:block.chest"));
        assertEquals(Optional.of(utterance(SoundEvents.CHEST_OPEN)), door.noise("open", utterance(SoundEvents.WOODEN_DOOR_OPEN)));
        assertEquals(Optional.empty(), blockWith(Blocks.OAK_DOOR, genes.noise(), Gene.NOTHING).noise("open", utterance(SoundEvents.WOODEN_DOOR_OPEN)));
    }

    @Test
    void familiesWithoutACounterpartStillAnswer() {
        BlockSoundGenes.vanilla().families().forEach(family -> assertTrue(family.noises().containsValue(family.counterpartOf("no_such_noise"))));
    }

    @Test
    void onlyNoisesOfBlocksAndItemsAreRecognised() {
        assertEquals(Optional.of("open"), NoiseFamily.kindOf(NoiseFamily.OF_BLOCKS, SoundEvents.CHEST_OPEN));
        assertEquals(Optional.empty(), NoiseFamily.kindOf(NoiseFamily.OF_BLOCKS, ByName.sound("block.wood.step")));
        assertEquals(Optional.empty(), NoiseFamily.kindOf(NoiseFamily.OF_BLOCKS, SoundEvents.SHEEP_STEP));
        assertEquals(Optional.of("strip"), NoiseFamily.kindOf(NoiseFamily.OF_ITEMS, ByName.sound("item.axe.strip")));
        assertEquals(Optional.of("throw"), NoiseFamily.kindOf(NoiseFamily.OF_ITEMS, SoundEvents.ENDER_PEARL_THROW));
        assertEquals(Optional.of("shoot"), NoiseFamily.kindOf(NoiseFamily.OF_ITEMS, SoundEvents.ARROW_SHOOT));
        assertEquals(Optional.empty(), NoiseFamily.kindOf(NoiseFamily.OF_ITEMS, SoundEvents.CHEST_OPEN));
    }

    @Test
    void nothingBorrowsLoudOrEndlessSounds() {
        List<SoundEvent> borrowed = itemGenes.library().sounds();
        assertFalse(borrowed.contains(SoundEvents.TRIDENT_THUNDER.value()));
        assertFalse(borrowed.contains(SoundEvents.ELYTRA_FLYING));
        assertTrue(BlockSoundGenes.vanilla().families().stream().noneMatch(family -> family.noises().containsValue(SoundEvents.PORTAL_TRAVEL)));
    }

    @Test
    void itemsKnowTheirOwnSounds() {
        Dna<Item> dna = vanilla(itemGenes.species());
        SoundLibrary library = itemGenes.library();
        assertEquals(library.valueOf(SoundEvents.GENERIC_EAT.value()), dna.valueOf(Items.APPLE, itemGenes.own().get(ItemSound.CONSUME)));
        assertEquals(library.valueOf(SoundEvents.ARMOR_EQUIP_IRON.value()), dna.valueOf(Items.IRON_HELMET, itemGenes.own().get(ItemSound.EQUIP)));
        assertTrue(Double.isNaN(dna.valueOf(Items.STONE, itemGenes.own().get(ItemSound.CONSUME))));
        assertTrue(Double.isNaN(dna.valueOf(Items.APPLE, itemGenes.own().get(ItemSound.BREAK))));
    }

    @Test
    void itemsCanSoundWrong() {
        double page = itemGenes.library().valueOf(ByName.sound("item.book.page_turn"));
        ItemSounds apple = itemWith(Items.APPLE, itemGenes.own().get(ItemSound.CONSUME), page);
        assertEquals(Optional.of(utterance(ByName.sound("item.book.page_turn"))), apple.own(ItemSound.CONSUME, utterance(SoundEvents.GENERIC_EAT.value())));
        ItemSounds sword = itemWith(Items.IRON_SWORD, itemGenes.strike(), Gene.NOTHING);
        assertEquals(Optional.empty(), sword.strike(utterance(SoundEvents.PLAYER_ATTACK_STRONG)));
        ItemSounds axe = itemWith(Items.IRON_AXE, itemGenes.noise(), familyOf(itemGenes.families(), "minecraft:item.shears"));
        assertEquals(Optional.of(utterance(ByName.sound("item.shears.snip"))), axe.noise("strip", utterance(ByName.sound("item.axe.strip"))));
    }

    private static double shareOfRightStepSounds(int layer) {
        BlockSoundGenes genes = BlockSoundGenes.vanilla();
        Dna<Block> vanilla = vanilla(genes.species());
        Gene<Block> step = genes.surface().get(SurfaceSound.STEP);
        Dna<Block> dna = new MutationEngine<>(genes.species(), 7L, MutationEngine.DEFAULT_MUTATION_CHANCE).dnaOf(Version.ordinary(layer));
        return genes.species().things().stream().mapToInt(block -> dna.changedFrom(vanilla, block, step).isEmpty() ? 1 : 0).average().orElseThrow();
    }

    @Test
    void soundsAreGuessedAndGetWorseWithDepth() {
        assertTrue(shareOfRightStepSounds(10) > 0.98);
        double deep = shareOfRightStepSounds(300);
        assertTrue(deep > 0.05 && deep < 0.5, "layer 300: " + deep);
    }

    @Test
    void deepLayersAreStillNoisy() {
        SoundDna sounds = new SoundDna(7L, MutationEngine.DEFAULT_MUTATION_CHANCE);
        Version deep = Version.ordinary(300);
        double silent = BlockSoundGenes.vanilla().species().things().stream()
                .mapToInt(block -> sounds.of(block, deep).surface(Surfaces.of(block.defaultBlockState())).sound(SurfaceSound.STEP).isEmpty() ? 1 : 0)
                .average().orElseThrow();
        assertTrue(silent > 0.0 && silent < 0.3, "share of silent blocks: " + silent);
    }

    @Test
    void everyMutationIsARealSound() {
        SoundDna sounds = new SoundDna(3L, ALWAYS);
        IntStream.rangeClosed(1, 3).mapToObj(Version::ordinary).forEach(version -> {
            for (Block block : BuiltInRegistries.BLOCK) {
                Surface surface = sounds.of(block, version).surface(Surfaces.of(block.defaultBlockState()));
                surface.sounds().values().forEach(sound -> assertTrue(BuiltInRegistries.SOUND_EVENT.getKey(sound) != null));
                assertTrue(surface.pitch() >= 0.49F && surface.pitch() <= 2.01F, block + " has pitch " + surface.pitch());
            }
        });
    }

    @Test
    void vanillaThingsNeverSoundWrong() {
        SoundDna sounds = new SoundDna(3L, ALWAYS);
        assertSame(BlockSounds.VANILLA, sounds.of(Blocks.STONE, Version.VANILLA));
        assertSame(ItemSounds.VANILLA, sounds.of(Items.APPLE, Version.VANILLA));
        assertSame(BlockSounds.VANILLA, sounds.of(Blocks.AIR, Version.ordinary(1)));
    }
}
