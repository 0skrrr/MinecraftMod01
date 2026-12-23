package dev.oskrrr.backrooms.features.dna;

record AxisChange(int axis, double amount) {
    static final int AXES = 3;
    static final double NO_CHANGE = 0.5;

    static AxisChange of(double value) {
        int axis = Math.min((int) value, AXES - 1);
        return new AxisChange(axis, PartGuess.likelyAmount(2.0 * (value - axis) - 1.0));
    }

    double amountAlong(int asked) {
        return asked == axis ? amount : 0.0;
    }
}
