package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;

record WearGround(HallwayMap map) {
    int under(BlockPos pos) {
        int storey = HallwayGrid.storeyAt(pos.getY());
        boolean isOutside = storey < 0 || storey >= HallwayGrid.STOREYS;
        if (isOutside || map.isSealed(HallwayGrid.cellAt(pos.getX()), storey, HallwayGrid.cellAt(pos.getZ()))) {
            return pos.getY();
        }
        return map.hallGroundAt(pos.getX(), pos.getZ()).orElseGet(() -> HallwayGrid.floorY(storey));
    }
}
