package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

final class MenuActions {
    private MenuActions() {
    }

    static Action.Work open(BorrowedMenus menu) {
        return (encounter, _) -> {
            if (encounter.entity() instanceof Player player) {
                ContainerLevelAccess access = accessTo(encounter);
                player.openMenu(new SimpleMenuProvider((id, inventory, _) -> menu.create(id, inventory, access), menu.title()));
            }
        };
    }

    private static ContainerLevelAccess accessTo(Encounter encounter) {
        return switch (encounter.cause()) {
            case Cause.OfBlock(_, BlockPos pos, _) -> ContainerLevelAccess.create(encounter.level(), pos);
            case Cause.OfCreature(LivingEntity creature, _) -> new CreatureAccess(creature);
            case Cause.OfItem(LivingEntity user) -> new CreatureAccess(user);
        };
    }
}
