package dev.oskrrr.backrooms.features.inventions;

import com.google.common.collect.Maps;
import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.behaviours.Trigger;
import dev.oskrrr.backrooms.features.dna.Idea;
import dev.oskrrr.backrooms.features.dna.Trait;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.Map;

public record BlockInvention(Block shape, Block colours, Block material, Map<Trigger, Behaviour> behaviours) implements Invention {
    static BlockInvention from(Idea idea, BlockState slot) {
        Map<Trigger, Behaviour> behaviours = new EnumMap<>(Trigger.class);
        for (Trigger trigger : Trigger.values()) {
            idea.behaviour(traitOf(trigger), strengthOf(trigger), BehaviourLibrary.actionsFor(trigger))
                    .ifPresent(behaviour -> behaviours.put(trigger, behaviour));
        }
        return new BlockInvention(
                idea.pick(Trait.SHAPE, slot.canOcclude() ? Ancestors.solidShapes() : Ancestors.looseShapes()),
                idea.pick(Trait.COLOURS, Ancestors.colours()),
                idea.pick(Trait.MATERIAL, Ancestors.materials(slot.getSoundType())),
                Maps.immutableEnumMap(behaviours));
    }

    private static Trait traitOf(Trigger trigger) {
        return switch (trigger) {
            case STEP -> Trait.STEP;
            case LAND -> Trait.LANDING;
            case TOUCH -> Trait.TOUCH;
            case USE -> Trait.USE;
        };
    }

    private static Trait strengthOf(Trigger trigger) {
        return switch (trigger) {
            case STEP -> Trait.STEP_STRENGTH;
            case LAND -> Trait.LANDING_STRENGTH;
            case TOUCH -> Trait.TOUCH_STRENGTH;
            case USE -> Trait.USE_STRENGTH;
        };
    }

    @Override
    public Item shapeItem() {
        return shape.asItem();
    }

    public BlockState shapeOf(BlockState slot) {
        return shape.defaultBlockState().trySetValue(HorizontalDirectionalBlock.FACING, slot.getValue(HorizontalDirectionalBlock.FACING));
    }
}
