package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;

public record CellSide(CellPos cell, Direction side) {
    public CellPos outside() {
        return cell.step(side);
    }

    public CellSide fromOutside() {
        return new CellSide(outside(), side.getOpposite());
    }
}
