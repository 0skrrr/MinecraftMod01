package dev.oskrrr.backrooms.features.inventions;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.shared.game.WholeNumbers;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.stream.Stream;

public final class InventionCommand {
    private static final String LAYER = "layer";

    private InventionCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Constants.MOD_ID)
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                .then(Commands.literal("inventions")
                        .executes(context -> list(context, Layers.numberOf(context.getSource().getLevel())))
                        .then(Commands.argument(LAYER, WholeNumbers.from(Layers.FIRST_LAYER))
                                .executes(context -> list(context, IntegerArgumentType.getInteger(context, LAYER))))));
    }

    private static int list(CommandContext<CommandSourceStack> context, int layer) {
        CommandSourceStack source = context.getSource();
        Version version = Version.ordinary(layer);
        LayerInventions inventions = LevelDna.of(source.getLevel()).inventionsOf(version);
        List<Component> names = Stream.concat(
                inventions.slots().map(slot -> linkTo(slot, inventions, version)),
                inventions.creatures().entrySet().stream().map(creature -> linkTo(creature.getKey(), creature.getValue(), version))).toList();
        source.sendSuccess(() -> names.isEmpty()
                ? Component.translatable("backrooms.inventions.command.none", layer)
                : Component.translatable("backrooms.inventions.command.list", layer, ComponentUtils.formatList(names, name -> name)), false);
        return names.size();
    }

    private static Component linkTo(Item slot, LayerInventions inventions, Version version) {
        String give = "/give @s %s[%s=\"%s\"]".formatted(BuiltInRegistries.ITEM.getKey(slot), Constants.id("version"), version);
        return link(inventions.of(slot).orElseThrow().name(), ChatFormatting.GREEN, give);
    }

    private static Component linkTo(EntityType<?> slot, CreatureInvention creature, Version version) {
        String summon = "/summon %s ~ ~ ~ {\"%s\":\"%s\"}".formatted(BuiltInRegistries.ENTITY_TYPE.getKey(slot), Constants.id("version"), version);
        return link(creature.name(), ChatFormatting.YELLOW, summon);
    }

    private static Component link(Component name, ChatFormatting colour, String command) {
        return ComponentUtils.wrapInSquareBrackets(name)
                .withStyle(style -> style.withColor(colour).withClickEvent(new ClickEvent.SuggestCommand(command)));
    }
}
