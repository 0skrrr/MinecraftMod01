package dev.oskrrr.backrooms.features.dna;

import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

final class ActiveElements {
    private static final ThreadLocal<@Nullable LayerElements> ACTIVE = new ThreadLocal<>();

    private ActiveElements() {
    }

    static @Nullable LayerElements get() {
        return ACTIVE.get();
    }

    static LayerElements orVanilla() {
        LayerElements active = ACTIVE.get();
        return active == null ? LayerElements.VANILLA : active;
    }

    static <R> R during(LayerElements elements, Supplier<R> work) {
        LayerElements before = ACTIVE.get();
        ACTIVE.set(elements);
        try {
            return work.get();
        } finally {
            ACTIVE.set(before);
        }
    }
}
