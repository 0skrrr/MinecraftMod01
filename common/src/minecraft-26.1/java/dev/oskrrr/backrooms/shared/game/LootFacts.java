package dev.oskrrr.backrooms.shared.game;

import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jspecify.annotations.Nullable;

public final class LootFacts {
    private LootFacts() {
    }

    public static <T> @Nullable T of(LootContext context, ContextKey<T> fact) {
        return context.getOptionalParameter(fact);
    }
}
