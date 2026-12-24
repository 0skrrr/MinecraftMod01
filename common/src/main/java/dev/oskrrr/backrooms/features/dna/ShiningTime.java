package dev.oskrrr.backrooms.features.dna;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

enum ShiningTime {
    ALWAYS {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return true;
        }
    },
    MOSTLY {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return level.getGameTime() % ROUND >= BREAK;
        }
    },
    RARELY {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return level.getGameTime() % ROUND < BREAK;
        }
    },
    BY_DAY {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return level.isBrightOutside();
        }
    },
    AT_NIGHT {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return !level.isBrightOutside();
        }
    },
    WITH_COMPANY {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return isSomeoneWithin(level, pos, COMPANY);
        }
    },
    IN_PRIVATE {
        @Override
        boolean isNow(Level level, BlockPos pos) {
            return !isSomeoneWithin(level, pos, TOO_CLOSE);
        }
    };

    static final List<ShiningTime> LIBRARY = List.of(MOSTLY, RARELY, BY_DAY, AT_NIGHT, WITH_COMPANY, IN_PRIVATE);

    private static final int ROUND = 24 * SharedConstants.TICKS_PER_SECOND;
    private static final int BREAK = 6 * SharedConstants.TICKS_PER_SECOND;
    private static final double COMPANY = 10.0;
    private static final double TOO_CLOSE = 5.0;

    abstract boolean isNow(Level level, BlockPos pos);

    private static boolean isSomeoneWithin(Level level, BlockPos pos, double distance) {
        return level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, distance);
    }
}
