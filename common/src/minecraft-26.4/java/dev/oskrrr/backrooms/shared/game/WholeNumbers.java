package dev.oskrrr.backrooms.shared.game;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.IntegerArgument;

public final class WholeNumbers {
    private WholeNumbers() {
    }

    public static ArgumentType<Integer> from(int lowest) {
        return IntegerArgument.integer(lowest);
    }

    public static ArgumentType<Integer> between(int lowest, int highest) {
        return IntegerArgument.integer(lowest, highest);
    }
}
