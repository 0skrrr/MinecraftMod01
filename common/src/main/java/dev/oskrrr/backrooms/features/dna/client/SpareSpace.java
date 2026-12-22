package dev.oskrrr.backrooms.features.dna.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class SpareSpace {
    private final int originX;
    private final int originY;
    private final int width;
    private final int height;
    private final List<Shelf> shelves = new ArrayList<>();
    private int usedHeight;

    SpareSpace(int originX, int originY, int width, int height) {
        this.originX = originX;
        this.originY = originY;
        this.width = width;
        this.height = height;
    }

    SpareSpace emptied() {
        return new SpareSpace(originX, originY, width, height);
    }

    Optional<Spot> take(int spotWidth, int spotHeight) {
        for (Shelf shelf : shelves) {
            if (shelf.height == spotHeight && shelf.usedWidth + spotWidth <= width) {
                return Optional.of(shelf.take(spotWidth));
            }
        }
        if (spotWidth > width || usedHeight + spotHeight > height) {
            return Optional.empty();
        }
        Shelf shelf = new Shelf(usedHeight, spotHeight);
        shelves.add(shelf);
        usedHeight += spotHeight;
        return Optional.of(shelf.take(spotWidth));
    }

    record Spot(int x, int y) {
    }

    private final class Shelf {
        private final int top;
        private final int height;
        private int usedWidth;

        private Shelf(int top, int height) {
            this.top = top;
            this.height = height;
        }

        private Spot take(int spotWidth) {
            Spot spot = new Spot(originX + usedWidth, originY + top);
            usedWidth += spotWidth;
            return spot;
        }
    }
}
