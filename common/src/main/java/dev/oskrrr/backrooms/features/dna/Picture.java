package dev.oskrrr.backrooms.features.dna;

public final class Picture {
    private static final int CELLS_PER_SIDE = 16;
    private static final int ALPHA_SHIFT = 24;

    private final int[] pixels;
    private final int width;
    private final int frameWidth;
    private final int frameHeight;
    private final int cellSize;

    public Picture(int[] pixels, int width, int frameWidth, int frameHeight) {
        this.pixels = pixels;
        this.width = width;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.cellSize = Math.max(1, Math.min(frameWidth, frameHeight) / CELLS_PER_SIDE);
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

    int columns() {
        return frameWidth / cellSize;
    }

    int rows() {
        return frameHeight / cellSize;
    }

    int colorOf(int column, int row) {
        return pixel(column * cellSize + cellSize / 2, row * cellSize + cellSize / 2);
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
        return new Picture(pixels.clone(), width, frameWidth, frameHeight);
    }

    void copyCell(Picture source, int fromColumn, int fromRow, int toColumn, int toRow) {
        for (int frameY = 0; frameY + frameHeight <= height(); frameY += frameHeight) {
            for (int frameX = 0; frameX + frameWidth <= width; frameX += frameWidth) {
                copySquare(source, frameX + fromColumn * cellSize, frameY + fromRow * cellSize,
                        frameX + toColumn * cellSize, frameY + toRow * cellSize);
            }
        }
    }

    private void copySquare(Picture source, int fromX, int fromY, int toX, int toY) {
        for (int line = 0; line < cellSize; line++) {
            System.arraycopy(source.pixels, (fromY + line) * width + fromX, pixels, (toY + line) * width + toX, cellSize);
        }
    }
}
