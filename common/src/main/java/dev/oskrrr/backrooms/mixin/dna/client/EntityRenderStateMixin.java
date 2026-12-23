package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.dna.VersionedEntity;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements VersionedEntity {
    @Unique
    private Version backrooms$version = Version.VANILLA;

    @Override
    public Version backrooms$version() {
        return backrooms$version;
    }

    @Override
    public void backrooms$rememberVersion(Version version) {
        backrooms$version = version;
    }
}
