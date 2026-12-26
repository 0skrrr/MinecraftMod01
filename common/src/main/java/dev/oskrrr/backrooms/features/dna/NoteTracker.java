package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.builds.PlacedBlocks;
import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import dev.oskrrr.backrooms.shared.game.WorldFacts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class NoteTracker {
    private NoteTracker() {
    }

    public static void onPlaced(Level level, BlockPos pos, Version version) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        note(level, pos, version);
        PlacementTracker.otherHalf(pos, state).ifPresent(half -> note(level, half, version));
    }

    public static void onChanged(Level level, BlockGetter chunk, BlockPos pos, BlockState newState) {
        LayerElements active = LayerElements.isElement(newState.getBlock()) ? ActiveElements.get() : null;
        if (active != null) {
            if (isNewlyPlaced(chunk.getBlockState(pos), newState)) {
                note(level, pos, active.version());
            }
            return;
        }
        if (LevelDna.of(level).notes().at(pos) != null && !keepsNote(level.isClientSide(), chunk.getBlockState(pos), newState)) {
            change(level, pos, null);
        }
    }

    public static Map<BlockPos, Version> notedAmong(Level level, List<BlockPos> positions) {
        BlockNotes notes = LevelDna.of(level).notes();
        Map<BlockPos, Version> noted = new HashMap<>();
        for (BlockPos pos : positions) {
            Version note = notes.at(pos);
            if (note != null) {
                noted.put(pos.immutable(), note);
            }
        }
        return noted;
    }

    public static void onPushed(Level level, Map<BlockPos, Version> noted, Direction direction) {
        noted.keySet().forEach(pos -> change(level, pos, null));
        noted.forEach((pos, version) -> change(level, pos.relative(direction), version));
    }

    public static void onReceived(Level level, ChunkNotesPayload payload) {
        Map<Integer, Version> noted = NoteGroup.ungroup(payload.noted());
        if (payload.isWholeChunk()) {
            LevelDna.of(level).notes().replaceChunk(payload.chunk().pack(), noted);
            LevelDna.of(level).lamps().lookAgainIn(payload.chunk().pack());
            return;
        }
        payload.forgotten().forEach(spot -> change(level, PlacedBlocks.unpack(payload.chunk(), spot), null));
        noted.forEach((spot, version) -> change(level, PlacedBlocks.unpack(payload.chunk(), spot), version));
    }

    static boolean keepsNote(boolean isClient, BlockState oldState, BlockState newState) {
        boolean isElementInvolved = !isClient && (LayerElements.isElement(oldState.getBlock()) || LayerElements.isElement(newState.getBlock()));
        return isElementInvolved ? isSameElement(oldState, newState) : !newState.isAir();
    }

    static boolean isNewlyPlaced(BlockState oldState, BlockState newState) {
        boolean becomesSource = newState.getFluidState().isSource() && !oldState.getFluidState().isSource();
        return becomesSource || !isSameElement(oldState, newState);
    }

    private static boolean isSameElement(BlockState oldState, BlockState newState) {
        if (oldState.getBlock() instanceof BaseFireBlock) {
            return newState.getBlock() instanceof BaseFireBlock;
        }
        Fluid oldFluid = fluidOf(oldState);
        return oldFluid != Fluids.EMPTY && oldFluid == fluidOf(newState);
    }

    private static Fluid fluidOf(BlockState state) {
        if (state.getBlock() instanceof IceBlock) {
            return Fluids.WATER;
        }
        return LayerElements.isElement(state.getBlock()) ? WorldFacts.sourceOf(state.getFluidState().getType()) : Fluids.EMPTY;
    }

    private static void note(Level level, BlockPos pos, Version version) {
        LevelDna dna = LevelDna.of(level);
        change(level, pos, version.equals(dna.ordinary()) ? null : version);
        dna.changes().replaced(pos);
    }

    private static void change(Level level, BlockPos pos, @Nullable Version after) {
        LevelDna dna = LevelDna.of(level);
        Version before = dna.notes().at(pos);
        if (Objects.equals(before, after)) {
            return;
        }
        dna.notes().put(pos, after);
        dna.lamps().lookAgainIn(ChunkPos.pack(pos));
        if (level instanceof ServerLevel serverLevel) {
            dna.changes().record(pos, before, after);
            WorldNotes.of(serverLevel.getServer()).setDirty();
        } else {
            BlockState state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        level.getChunkSource().getLightEngine().checkBlock(pos);
    }
}
