package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.shared.game.VanillaThings;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;
import java.util.function.Predicate;

enum Talent {
    EATEN(
            components -> components.has(DataComponents.FOOD) && components.has(DataComponents.CONSUMABLE),
            DataComponents.FOOD, DataComponents.CONSUMABLE, DataComponents.USE_REMAINDER),
    WIELDED(
            components -> components.has(DataComponents.MAX_DAMAGE) && (components.has(DataComponents.TOOL)
                    || components.has(DataComponents.WEAPON) || components.has(DataComponents.BLOCKS_ATTACKS)),
            DataComponents.MAX_DAMAGE, DataComponents.DAMAGE, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE, DataComponents.ATTRIBUTE_MODIFIERS,
            DataComponents.TOOL, DataComponents.WEAPON, DataComponents.BLOCKS_ATTACKS, DataComponents.ATTACK_RANGE, DataComponents.DAMAGE_TYPE,
            DataComponents.PIERCING_WEAPON, DataComponents.KINETIC_WEAPON, VanillaThings.ATTACK_ANIMATION,
            DataComponents.MINIMUM_ATTACK_CHARGE, DataComponents.USE_EFFECTS),
    WORN(
            Talent::canBeWorn,
            DataComponents.EQUIPPABLE, DataComponents.MAX_DAMAGE, DataComponents.DAMAGE, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE,
            DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.GLIDER);

    private final Predicate<DataComponentMap> test;
    private final List<DataComponentType<?>> components;

    Talent(Predicate<DataComponentMap> test, DataComponentType<?>... components) {
        this.test = test;
        this.components = List.of(components);
    }

    boolean isTalentOf(DataComponentMap item) {
        return test.test(item);
    }

    List<DataComponentType<?>> components() {
        return components;
    }

    private static boolean canBeWorn(DataComponentMap item) {
        Equippable equippable = item.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.swappable()
                && equippable.allowedEntities().isEmpty() && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }
}
