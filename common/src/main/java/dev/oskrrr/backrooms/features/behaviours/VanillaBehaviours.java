package dev.oskrrr.backrooms.features.behaviours;

import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.Optional;

public final class VanillaBehaviours {
    private static final Behaviour BED_BOUNCE = Behaviour.withSetting(Action.BOUNCE, 0.66);

    private static final Map<Block, Behaviour> STEP = Map.of(
            Blocks.MAGMA_BLOCK, Behaviour.withSetting(Action.HURT, 1.0),
            Blocks.SLIME_BLOCK, Behaviour.withSetting(Action.DRAG, 0.4));
    private static final Map<Block, Behaviour> LAND = Map.of(
            Blocks.SLIME_BLOCK, Behaviour.withSetting(Action.BOUNCE, 1.0),
            Blocks.HAY_BLOCK, Behaviour.withSetting(Action.SCALE_FALL_DAMAGE, 0.2),
            Blocks.HONEY_BLOCK, Behaviour.withSetting(Action.SCALE_FALL_DAMAGE, 0.2));
    private static final Map<Block, Behaviour> TOUCH = Map.of(
            Blocks.CACTUS, Behaviour.withSetting(Action.HURT, 1.0),
            Blocks.COBWEB, Behaviour.withSetting(Action.DRAG, 0.25),
            Blocks.WITHER_ROSE, Behaviour.withSetting(Action.WITHER, 2.0));
    private static final Map<Block, Behaviour> USE = Map.ofEntries(
            Map.entry(Blocks.CRAFTING_TABLE, Behaviour.of(Action.OPEN_CRAFTING_TABLE)),
            Map.entry(Blocks.STONECUTTER, Behaviour.of(Action.OPEN_STONECUTTER)),
            Map.entry(Blocks.LOOM, Behaviour.of(Action.OPEN_LOOM)),
            Map.entry(Blocks.CARTOGRAPHY_TABLE, Behaviour.of(Action.OPEN_CARTOGRAPHY_TABLE)),
            Map.entry(Blocks.GRINDSTONE, Behaviour.of(Action.OPEN_GRINDSTONE)),
            Map.entry(Blocks.SMITHING_TABLE, Behaviour.of(Action.OPEN_SMITHING_TABLE)),
            Map.entry(Blocks.ANVIL, Behaviour.of(Action.OPEN_ANVIL)),
            Map.entry(Blocks.CHIPPED_ANVIL, Behaviour.of(Action.OPEN_ANVIL)),
            Map.entry(Blocks.DAMAGED_ANVIL, Behaviour.of(Action.OPEN_ANVIL)),
            Map.entry(Blocks.ENDER_CHEST, Behaviour.of(Action.OPEN_ENDER_CHEST)));

    private static final Map<EntityType<?>, Behaviour> HIT = Map.of(
            VanillaCreatures.BEE, Behaviour.withSetting(Action.POISON, 10.0),
            VanillaCreatures.CAVE_SPIDER, Behaviour.withSetting(Action.POISON, 7.0),
            VanillaCreatures.PUFFERFISH, Behaviour.withSetting(Action.POISON, 6.0),
            VanillaCreatures.HUSK, Behaviour.withSetting(Action.HUNGER, 7.0),
            VanillaCreatures.WITHER_SKELETON, Behaviour.withSetting(Action.WITHER, 10.0),
            VanillaCreatures.WITHER, Behaviour.withSetting(Action.WITHER, 10.0),
            VanillaCreatures.SHULKER, Behaviour.withSetting(Action.LEVITATION, 10.0));

    private static final Map<EntityType<?>, Action> TOUCH_OF_A_CREATURE = Map.of(
            VanillaCreatures.SLIME, Action.HURT,
            VanillaCreatures.MAGMA_CUBE, Action.HURT,
            VanillaCreatures.PUFFERFISH, Action.POISON);
    private static final Map<EntityType<?>, Action> USE_OF_A_CREATURE = Map.ofEntries(
            Map.entry(VanillaCreatures.COW, Action.GIVE_MILK),
            Map.entry(VanillaCreatures.MOOSHROOM, Action.GIVE_MILK),
            Map.entry(VanillaCreatures.GOAT, Action.GIVE_MILK),
            Map.entry(VanillaCreatures.HORSE, Action.CARRY),
            Map.entry(VanillaCreatures.DONKEY, Action.CARRY),
            Map.entry(VanillaCreatures.MULE, Action.CARRY),
            Map.entry(VanillaCreatures.SKELETON_HORSE, Action.CARRY),
            Map.entry(VanillaCreatures.ZOMBIE_HORSE, Action.CARRY),
            Map.entry(VanillaCreatures.CAMEL, Action.CARRY),
            Map.entry(VanillaCreatures.LLAMA, Action.CARRY),
            Map.entry(VanillaCreatures.TRADER_LLAMA, Action.CARRY),
            Map.entry(VanillaCreatures.PIG, Action.CARRY),
            Map.entry(VanillaCreatures.STRIDER, Action.CARRY),
            Map.entry(VanillaCreatures.HAPPY_GHAST, Action.CARRY));

    private VanillaBehaviours() {
    }

    public static Optional<Behaviour> of(Block block, Trigger trigger) {
        return Optional.ofNullable(switch (trigger) {
            case STEP -> STEP.get(block);
            case LAND -> block instanceof BedBlock ? BED_BOUNCE : LAND.get(block);
            case TOUCH -> TOUCH.get(block);
            case USE -> USE.get(block);
        });
    }

    public static Optional<Behaviour> ofHit(EntityType<?> creature) {
        return Optional.ofNullable(HIT.get(creature));
    }

    public static Action meaningOfTouch(EntityType<?> creature) {
        return TOUCH_OF_A_CREATURE.getOrDefault(creature, Action.NOTHING);
    }

    public static Action meaningOfUse(EntityType<?> creature) {
        return USE_OF_A_CREATURE.getOrDefault(creature, Action.NOTHING);
    }
}
