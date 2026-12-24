package dev.oskrrr.backrooms.features.inventions.client;

import dev.oskrrr.backrooms.features.dna.client.Look;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

import java.util.Optional;

final class InventedCreatureRenderState extends EntityRenderState {
    Optional<Dressed> dressed = Optional.empty();

    record Dressed(EntityRenderState costume, Look look) {
    }
}
