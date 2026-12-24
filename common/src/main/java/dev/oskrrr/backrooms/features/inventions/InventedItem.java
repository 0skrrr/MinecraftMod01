package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Cause;
import dev.oskrrr.backrooms.features.behaviours.Encounter;
import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class InventedItem extends Item implements Inventable {
    private static final int TICKS_BETWEEN_USES = 60;

    InventedItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        LevelDna.of(level).items().finishInvention(stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionResult usual = super.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        Optional<Behaviour> use = usual == InteractionResult.PASS ? inventionOf(stack, level).flatMap(ItemInvention::use) : Optional.empty();
        if (use.isEmpty()) {
            return usual;
        }
        player.getCooldowns().addCooldown(stack, TICKS_BETWEEN_USES);
        run(use.get(), new Cause.OfItem(player), player);
        stack.hurtAndBreak(1, player, hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        Optional<Behaviour> use = inventionOf(stack, level).flatMap(ItemInvention::use);
        ItemStack left = super.finishUsingItem(stack, level, user);
        use.ifPresent(behaviour -> run(behaviour, new Cause.OfItem(user), user));
        return left;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        inventionOf(stack, attacker.level()).flatMap(ItemInvention::hit)
                .ifPresent(behaviour -> run(behaviour, new Cause.OfCreature(attacker), victim));
    }

    private static Optional<ItemInvention> inventionOf(ItemStack stack, Level level) {
        return LevelDna.of(level).inventionsOf(ItemVersions.of(stack)).thingOf(stack.getItem());
    }

    private static void run(Behaviour behaviour, Cause cause, LivingEntity affected) {
        if (!affected.level().isClientSide() && affected.isAlive()) {
            behaviour.run(new Encounter(cause, affected));
        }
    }
}
