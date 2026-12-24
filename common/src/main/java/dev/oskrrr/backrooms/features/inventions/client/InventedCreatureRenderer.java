package dev.oskrrr.backrooms.features.inventions.client;

import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.client.CreatureLooks;
import dev.oskrrr.backrooms.features.dna.client.Look;
import dev.oskrrr.backrooms.features.dna.client.Looks;
import dev.oskrrr.backrooms.features.inventions.CreatureInvention;
import dev.oskrrr.backrooms.features.inventions.InventedCreature;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import java.util.Map;
import java.util.Optional;

public final class InventedCreatureRenderer extends EntityRenderer<InventedCreature, InventedCreatureRenderState> {
    private final Map<InventedCreature, Costume> costumes = new MapMaker().weakKeys().makeMap();

    public InventedCreatureRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public InventedCreatureRenderState createRenderState() {
        return new InventedCreatureRenderState();
    }

    @Override
    public void extractRenderState(InventedCreature creature, InventedCreatureRenderState state, float partialTicks) {
        super.extractRenderState(creature, state, partialTicks);
        state.dressed = creature.invention().flatMap(invention -> dress(creature, invention, state, partialTicks));
    }

    private Optional<InventedCreatureRenderState.Dressed> dress(
            InventedCreature creature, CreatureInvention invention, InventedCreatureRenderState state, float partialTicks) {
        Look look = Looks.inColoursOf(invention.colours(), LevelDna.of(creature.level()), EntityVersions.of(creature));
        return costumeOf(creature, invention).map(costume -> {
            EntityRenderState worn = costume.extract(creature, entityRenderDispatcher, partialTicks);
            worn.outlineColor = state.outlineColor;
            return new InventedCreatureRenderState.Dressed(worn, look);
        });
    }

    private Optional<Costume> costumeOf(InventedCreature creature, CreatureInvention invention) {
        Costume known = costumes.get(creature);
        if (known != null && known.isOf(invention.body())) {
            return Optional.of(known);
        }
        Optional<Costume> made = Costume.make(invention.body(), creature.level());
        made.ifPresent(costume -> costumes.put(creature, costume));
        return made;
    }

    @Override
    protected float getShadowRadius(InventedCreatureRenderState state) {
        return state.boundingBoxWidth / 2.0F;
    }

    @Override
    public void submit(InventedCreatureRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        state.dressed.ifPresent(dressed -> submit(dressed, poseStack, collector, camera));
    }

    private void submit(InventedCreatureRenderState.Dressed dressed, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        EntityRenderState costume = dressed.costume();
        CreatureLooks.drawInColoursOf(dressed.look(), costume,
                () -> entityRenderDispatcher.getRenderer(costume).submit(costume, poseStack, collector, camera));
    }
}
