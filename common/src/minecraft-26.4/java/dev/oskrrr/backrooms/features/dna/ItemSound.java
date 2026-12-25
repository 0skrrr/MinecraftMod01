package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.equipment.Equippable;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

public enum ItemSound {
    CONSUME(components -> Optional.ofNullable(components.get(DataComponents.CONSUMABLE)).flatMap(Consumable::sound)),
    EQUIP(components -> Optional.ofNullable(components.get(DataComponents.EQUIPPABLE)).flatMap(Equippable::equipSound)),
    BREAK(components -> components.has(DataComponents.MAX_DAMAGE) ? Optional.ofNullable(components.get(DataComponents.BREAK_SOUND)) : Optional.empty());

    private final Function<DataComponentMap, Optional<Holder<SoundEvent>>> vanilla;

    ItemSound(Function<DataComponentMap, Optional<Holder<SoundEvent>>> vanilla) {
        this.vanilla = vanilla;
    }

    Optional<SoundEvent> vanillaOf(DataComponentMap components) {
        return vanilla.apply(components).map(Holder::value);
    }

    String lowerCaseName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
