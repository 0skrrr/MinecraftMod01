package dev.oskrrr.backrooms.features.copies;

record FlatterTerrain(Terrain original, int flatY, double heightKept) implements Terrain {
    @Override
    public int surfaceY(int x, int z) {
        return flattened(original.surfaceY(x, z));
    }

    @Override
    public int groundY(int x, int z) {
        return flattened(original.groundY(x, z));
    }

    int flattened(int y) {
        return flatY + (int) Math.round((y - flatY) * heightKept);
    }
}
