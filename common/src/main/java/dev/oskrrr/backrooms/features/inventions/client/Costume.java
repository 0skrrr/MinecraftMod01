package dev.oskrrr.backrooms.features.inventions.client;

import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.VersionedEntity;
import dev.oskrrr.backrooms.features.inventions.InventedCreature;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.Optional;

record Costume(LivingEntity body) {
    static Optional<Costume> make(EntityType<?> type, Level level) {
        return type.create(level, EntitySpawnReason.LOAD) instanceof LivingEntity body ? Optional.of(new Costume(body)) : Optional.empty();
    }

    boolean isOf(EntityType<?> type) {
        return body.getType() == type;
    }

    EntityRenderState extract(InventedCreature wearer, EntityRenderDispatcher dispatcher, float partialTicks) {
        imitate(wearer);
        EntityRenderState state = dispatcher.extractEntity(body, partialTicks);
        if (state instanceof LivingEntityRenderState living && wearer.isAlive()) {
            living.walkAnimationPos = wearer.walkAnimation.position(partialTicks);
            living.walkAnimationSpeed = wearer.walkAnimation.speed(partialTicks);
        }
        return state;
    }

    private void imitate(InventedCreature wearer) {
        ((VersionedEntity) body).backrooms$rememberVersion(EntityVersions.of(wearer));
        body.getAttribute(Attributes.SCALE).setBaseValue(wearer.getAttributeValue(Attributes.SCALE));
        body.setId(wearer.getId());
        body.setPos(wearer.position());
        body.xo = wearer.xo;
        body.yo = wearer.yo;
        body.zo = wearer.zo;
        body.xOld = wearer.xOld;
        body.yOld = wearer.yOld;
        body.zOld = wearer.zOld;
        body.setXRot(wearer.getXRot());
        body.setYRot(wearer.getYRot());
        body.xRotO = wearer.xRotO;
        body.yRotO = wearer.yRotO;
        body.yBodyRot = wearer.yBodyRot;
        body.yBodyRotO = wearer.yBodyRotO;
        body.yHeadRot = wearer.yHeadRot;
        body.yHeadRotO = wearer.yHeadRotO;
        body.tickCount = wearer.tickCount;
        body.hurtTime = wearer.hurtTime;
        body.deathTime = wearer.deathTime;
        body.setOnGround(wearer.onGround());
        body.setInvisible(wearer.isInvisible());
        body.setDeltaMovement(wearer.getDeltaMovement());
    }
}
