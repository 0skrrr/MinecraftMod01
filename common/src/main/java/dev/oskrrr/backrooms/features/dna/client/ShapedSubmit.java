package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.BodyShape;

public interface ShapedSubmit {
    BodyShape backrooms$shape();

    void backrooms$useShape(BodyShape shape);
}
