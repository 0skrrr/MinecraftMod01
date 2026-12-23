package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.behaviours.Behaviour;
import dev.oskrrr.backrooms.features.behaviours.Cause;
import dev.oskrrr.backrooms.features.behaviours.Encounter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

import java.util.Optional;

public final class CreatureUse {
    private CreatureUse() {
    }

    public static Optional<InteractionResult> use(Mob creature, Player player, InteractionHand hand) {
        return isFeeding(creature, player.getItemInHand(hand))
                ? Optional.empty()
                : LayerCreatures.rulesOf(creature).contact().use().map(behaviour -> use(behaviour, creature, player));
    }

    public static boolean resistsShears(LivingEntity creature, ItemStack held) {
        return held.getItem() instanceof ShearsItem && LayerCreatures.rulesOf(creature).contact().use().isPresent();
    }

    public static ItemStack markGoods(LivingEntity creature, ItemStack goods) {
        return LevelDna.of(creature.level()).items().withVersion(goods, EntityVersions.of(creature));
    }

    private static InteractionResult use(Behaviour behaviour, Mob creature, Player player) {
        if (isReachingPast(player) || !behaviour.answers(creature, player)) {
            return InteractionResult.PASS;
        }
        if (!creature.level().isClientSide()) {
            behaviour.run(new Encounter(new Cause.OfCreature(creature, goods -> markGoods(creature, goods)), player));
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isFeeding(Mob creature, ItemStack held) {
        return creature instanceof Animal animal && animal.isFood(held);
    }

    private static boolean isReachingPast(Player player) {
        return player.isSecondaryUseActive() && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty());
    }
}
