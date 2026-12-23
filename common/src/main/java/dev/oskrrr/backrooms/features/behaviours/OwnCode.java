package dev.oskrrr.backrooms.features.behaviours;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OwnCode {
    private static final Set<Class<?>> PLAIN = Set.of(Block.class, BlockBehaviour.class);

    private OwnCode() {
    }

    public static Optional<String> of(Block block, Trigger trigger) {
        String owners = methodsBehind(trigger)
                .map(method -> ownerOf(method, block.getClass()))
                .flatMap(Optional::stream)
                .map(Class::getName)
                .collect(Collectors.joining(" "));
        return owners.isEmpty() ? Optional.empty() : Optional.of(owners);
    }

    private static Stream<String> methodsBehind(Trigger trigger) {
        return switch (trigger) {
            case STEP -> Stream.of("stepOn");
            case LAND -> Stream.of("fallOn", "updateEntityMovementAfterFallOn");
            case TOUCH -> Stream.of("entityInside");
            case USE -> Stream.of("useWithoutItem", "useItemOn");
        };
    }

    private static Optional<Class<?>> ownerOf(String method, Class<?> start) {
        Class<?> type = start;
        while (type != null && !PLAIN.contains(type) && !declares(method, type)) {
            type = type.getSuperclass();
        }
        return type == null || PLAIN.contains(type) ? Optional.empty() : Optional.of(type);
    }

    private static boolean declares(String method, Class<?> type) {
        try {
            return Arrays.stream(type.getDeclaredMethods()).anyMatch(declared -> declared.getName().equals(method));
        } catch (LinkageError unreadable) {
            return true;
        }
    }
}
