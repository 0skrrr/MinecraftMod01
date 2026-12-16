package dev.oskrrr.backrooms.features.hallways;

import java.util.List;
import java.util.stream.IntStream;

public record Footprint(RoomShape shape, CellPos corner, Orientation orientation) {
    public static List<Footprint> covering(RoomShape shape, CellPos cell) {
        return Orientation.ALL.stream()
                .flatMap(orientation -> cellsOf(shape, orientation).stream()
                        .map(offset -> new Footprint(shape, cell.minus(offset), orientation)))
                .toList();
    }

    public List<CellPos> cells() {
        return cellsOf(shape, orientation).stream().map(corner::plus).toList();
    }

    public CellSide door() {
        return place(shape.door());
    }

    public CellSide place(CellSide side) {
        CellPos offset = orientation.apply(side.cell().x(), side.cell().z(), shape.width(), shape.depth());
        return new CellSide(corner.plus(offset), orientation.apply(side.side()));
    }

    private static List<CellPos> cellsOf(RoomShape shape, Orientation orientation) {
        return IntStream.range(0, shape.width() * shape.depth())
                .mapToObj(index -> orientation.apply(index % shape.width(), index / shape.width(), shape.width(), shape.depth()))
                .toList();
    }
}
