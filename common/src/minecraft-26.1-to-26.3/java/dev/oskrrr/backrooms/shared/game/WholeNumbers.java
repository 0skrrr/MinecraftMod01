package dev.oskrrr.backrooms.shared.game;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;

public final class WholeNumbers {
    private WholeNumbers() {
    }

    public static ArgumentType<Integer> from(int lowest) {
        return IntegerArgumentType.integer(lowest);
    }

    public static ArgumentType<Integer> between(int lowest, int highest) {
        return IntegerArgumentType.integer(lowest, highest);
    }
}
