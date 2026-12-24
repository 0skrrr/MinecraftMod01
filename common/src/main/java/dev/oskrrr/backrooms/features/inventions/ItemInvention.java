package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.BehaviourLibrary;
import dev.oskrrr.backrooms.features.dna.Idea;
import dev.oskrrr.backrooms.features.dna.Trait;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

public record ItemInvention(
        Item shapeItem, Block colours, Optional<Gift> gift, Optional<Behaviour> use, Optional<Behaviour> hit) implements Invention {
    private static final List<Optional<Talent>> TALENTS = List.of(
            Optional.of(Talent.EATEN), Optional.of(Talent.WIELDED), Optional.of(Talent.WORN), Optional.empty());

    static ItemInvention from(Idea idea) {
        return new ItemInvention(
                idea.pick(Trait.SHAPE, Ancestors.itemShapes()),
                idea.pick(Trait.COLOURS, Ancestors.colours()),
                idea.pick(Trait.TALENT, TALENTS).map(talent -> new Gift(talent, idea.pick(Trait.DONOR, Ancestors.donorsOf(talent)))),
                idea.behaviour(Trait.USE, Trait.USE_STRENGTH, BehaviourLibrary.actionsOfUsingAnItem()),
                idea.behaviour(Trait.HIT, Trait.HIT_STRENGTH, BehaviourLibrary.actionsOfAHit()));
    }

    @Override
    public void giveTo(ItemStack stack, UnaryOperator<ItemStack> inItsVersion) {
        int wear = stack.getDamageValue();
        Invention.super.giveTo(stack, inItsVersion);
        gift.ifPresent(present -> present.giveTo(stack, inItsVersion));
        if (stack.isDamageableItem()) {
            stack.set(DataComponents.MAX_STACK_SIZE, 1);
            stack.setDamageValue(Math.min(wear, stack.getMaxDamage() - 1));
        }
    }

    public record Gift(Talent talent, Item donor) {
        private void giveTo(ItemStack stack, UnaryOperator<ItemStack> inItsVersion) {
            ItemStack giver = inItsVersion.apply(new ItemStack(donor));
            talent.components().forEach(component -> Invention.copy(component, giver.getComponents(), stack));
        }
    }
}
