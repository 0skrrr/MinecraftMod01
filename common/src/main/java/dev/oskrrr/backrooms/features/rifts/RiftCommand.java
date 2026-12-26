package dev.oskrrr.backrooms.features.rifts;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.shared.game.WholeNumbers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.List;

public final class RiftCommand {
    private static final String POSITION = "position";
    private static final String LENGTH = "length";
    private static final String LAYER = "layer";
    private static final int SUCCESS = 1;
    private static final SimpleCommandExceptionType NO_ROOM =
            new SimpleCommandExceptionType(Component.translatable("backrooms.rifts.command.noRoom"));

    private RiftCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Constants.MOD_ID)
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                .then(Commands.literal("rift")
                        .then(Commands.literal("place")
                                .then(Commands.literal("floor").then(floorArguments()))
                                .then(Commands.literal("wall").then(wallArguments())))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> floorArguments() {
        var position = Commands.argument(POSITION, BlockPosArgument.blockPos());
        for (Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
            position.then(Commands.literal(axis.getName())
                    .then(lengthAndLayer((openBlock, length) -> RiftSeam.onFloor(openBlock, axis, length))));
        }
        return position;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wallArguments() {
        var position = Commands.argument(POSITION, BlockPosArgument.blockPos());
        for (Direction face : Direction.Plane.HORIZONTAL) {
            position.then(Commands.literal(face.getName())
                    .then(lengthAndLayer((openBlock, length) -> RiftSeam.onWall(openBlock, face, length))));
        }
        return position;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> lengthAndLayer(SeamFactory seams) {
        return Commands.argument(LENGTH, WholeNumbers.between(RiftSeam.MIN_LENGTH, RiftSeam.MAX_LENGTH))
                .executes(context -> place(context, seams, pickLayer(context.getSource().getLevel())))
                .then(Commands.argument(LAYER, WholeNumbers.from(Layers.FIRST_LAYER))
                        .executes(context -> place(context, seams, IntegerArgumentType.getInteger(context, LAYER))));
    }

    private static int pickLayer(ServerLevel level) {
        return TargetLayerPicker.pick(level.getRandom(), Layers.numberOf(level));
    }

    private static int place(CommandContext<CommandSourceStack> context, SeamFactory seams, int layer) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        BlockPos openBlock = BlockPosArgument.getLoadedBlockPos(context, POSITION);
        RiftSeam seam = seams.create(openBlock, IntegerArgumentType.getInteger(context, LENGTH));
        if (!Rifts.canOpen(level, seam)) {
            throw NO_ROOM.create();
        }
        Rifts.open(level, new Rift(seam, layer));
        source.sendSuccess(() -> Component.translatable("backrooms.rifts.command.placed",
                openBlock.getX(), openBlock.getY(), openBlock.getZ()), true);
        return SUCCESS;
    }

    @FunctionalInterface
    private interface SeamFactory {
        RiftSeam create(BlockPos openBlock, int length);
    }
}
