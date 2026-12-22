package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

final class MenuActions {
    private MenuActions() {
    }

    static Action.Work open(BorrowedMenus menu) {
        return (encounter, _) -> {
            if (encounter.entity() instanceof Player player) {
                ContainerLevelAccess access = ContainerLevelAccess.create(encounter.level(), encounter.pos());
                player.openMenu(new SimpleMenuProvider((id, inventory, _) -> menu.create(id, inventory, access), menu.title()));
            }
        };
    }
}
