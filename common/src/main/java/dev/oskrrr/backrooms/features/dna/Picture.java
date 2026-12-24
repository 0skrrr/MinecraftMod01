package dev.oskrrr.backrooms.features.dna;

import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class Picture {
    private static final int CELLS_PER_SIDE = 16;
    private static final int ALPHA_SHIFT = 24;
    private static final int ALPHA_MASK = 0xFF << ALPHA_SHIFT;

    private final int[] pixels;
    private final int width;
    private final int frameWidth;
    private final int frameHeight;
    private final int cellSize;
    private final boolean keepsOutline;

    public Picture(int[] pixels, int width, int frameWidth, int frameHeight) {
        this(pixels, width, frameWidth, frameHeight, Math.max(1, Math.min(frameWidth, frameHeight) / CELLS_PER_SIDE), false);
    }

    private Picture(int[] pixels, int width, int frameWidth, int frameHeight, int cellSize, boolean keepsOutline) {
        this.pixels = pixels;
        this.width = width;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.cellSize = cellSize;
        this.keepsOutline = keepsOutline;
    }

    public static Picture ofSkin(int[] pixels, int width, int pixelSize) {
        return new Picture(pixels, width, width, pixels.length / width, pixelSize, true);
    }

    public int width() {
        return width;
    }

    public int height() {
        return pixels.length / width;
    }

    public int pixel(int x, int y) {
        return pixels[y * width + x];
    }

    IntStream visiblePixels() {
        return IntStream.of(pixels).filter(pixel -> pixel >>> ALPHA_SHIFT != 0);
    }

    Picture recoloured(IntUnaryOperator colours) {
        int[] recoloured = IntStream.of(pixels)
                .map(pixel -> pixel >>> ALPHA_SHIFT == 0 ? pixel : pixel & ALPHA_MASK | colours.applyAsInt(pixel) & ~ALPHA_MASK).toArray();
        return new Picture(recoloured, width, frameWidth, frameHeight, cellSize, keepsOutline);
    }

    int columns() {
        return frameWidth / cellSize;
    }

    int rows() {
        return frameHeight / cellSize;
    }

    int colorOf(int column, int row) {
        return pixel(column * cellSize + cellSize / 2, row * cellSize + cellSize / 2);
    }

    int colorOf(int cell) {
        return colorOf(cell % columns(), cell / columns());
    }

    CellGrid untouchableCells() {
        CellGrid untouchable = new CellGrid(columns(), rows());
        if (keepsOutline) {
            for (int index = 0; index < pixels.length; index++) {
                int column = index % width / cellSize;
                int row = index / width / cellSize;
                if (pixels[index] >>> ALPHA_SHIFT == 0 && column < columns() && row < rows()) {
                    untouchable.mark(untouchable.cellAt(column, row));
                }
            }
        }
        return untouchable;
    }

    boolean isInvisible() {
        for (int pixel : pixels) {
            if (pixel >>> ALPHA_SHIFT != 0) {
                return false;
            }
        }
        return true;
    }

    Picture copy() {
        return new Picture(pixels.clone(), width, frameWidth, frameHeight, cellSize, keepsOutline);
    }

    void copyCell(Picture source, int from, int to) {
        copyCell(source, from % columns(), from / columns(), to % columns(), to / columns());
    }

    private void copyCell(Picture source, int fromColumn, int fromRow, int toColumn, int toRow) {
        for (int frameY = 0; frameY + frameHeight <= height(); frameY += frameHeight) {
            for (int frameX = 0; frameX + frameWidth <= width; frameX += frameWidth) {
                copySquare(source, frameX + fromColumn * cellSize, frameY + fromRow * cellSize,
                        frameX + toColumn * cellSize, frameY + toRow * cellSize);
            }
        }
    }

    private void copySquare(Picture source, int fromX, int fromY, int toX, int toY) {
        for (int line = 0; line < cellSize; line++) {
            int from = (fromY + line) * width + fromX;
            int to = (toY + line) * width + toX;
            for (int column = 0; column < cellSize; column++) {
                pixels[to + column] = keepsOutline
                        ? pixels[to + column] & ALPHA_MASK | source.pixels[from + column] & ~ALPHA_MASK
                        : source.pixels[from + column];
            }
        }
    }
}
