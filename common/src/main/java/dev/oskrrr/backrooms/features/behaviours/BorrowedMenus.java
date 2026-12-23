package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;

enum BorrowedMenus {
    CRAFTING_TABLE("container.crafting", (id, inventory, access) -> new CraftingMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    STONECUTTER("container.stonecutter", (id, inventory, access) -> new StonecutterMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    LOOM("container.loom", (id, inventory, access) -> new LoomMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    CARTOGRAPHY_TABLE("container.cartography_table", (id, inventory, access) -> new CartographyTableMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    GRINDSTONE("container.grindstone_title", (id, inventory, access) -> new GrindstoneMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    SMITHING_TABLE("container.upgrade", (id, inventory, access) -> new SmithingMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    ANVIL("container.repair", (id, inventory, access) -> new AnvilMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return isInReach(access, player);
        }
    }),
    ENDER_CHEST("container.enderchest", (id, inventory, access) ->
            new ChestMenu(MenuType.GENERIC_9x3, id, inventory, inventory.player.getEnderChestInventory(), BorrowedMenus.ENDER_CHEST_ROWS) {
                @Override
                public boolean stillValid(Player player) {
                    return isInReach(access, player);
                }
            });

    private static final int ENDER_CHEST_ROWS = 3;
    private static final double EXTRA_REACH = 4.0;

    private final Component title;
    private final Factory factory;

    BorrowedMenus(String titleKey, Factory factory) {
        this.title = Component.translatable(titleKey);
        this.factory = factory;
    }

    Component title() {
        return title;
    }

    AbstractContainerMenu create(int id, Inventory inventory, ContainerLevelAccess access) {
        return factory.create(id, inventory, access);
    }

    private static boolean isInReach(ContainerLevelAccess access, Player player) {
        if (access instanceof CreatureAccess creature) {
            return creature.isInReach(player, EXTRA_REACH);
        }
        return access.evaluate(
                (level, pos) -> !level.getBlockState(pos).isAir() && player.isWithinBlockInteractionRange(pos, EXTRA_REACH), true);
    }

    private interface Factory {
        AbstractContainerMenu create(int id, Inventory inventory, ContainerLevelAccess access);
    }
}
