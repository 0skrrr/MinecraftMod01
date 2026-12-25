package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.mixin.dna.client.RenderSetupAccessor;
import dev.oskrrr.backrooms.mixin.dna.client.RenderTypeAccessor;
import dev.oskrrr.backrooms.mixin.dna.client.TextureBindingAccessor;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.Optional;

final class TexturedType {
    private static final String MAIN_TEXTURE = "Sampler0";
    private static final String PAINTED = "painted";

    private TexturedType() {
    }

    static Optional<Identifier> textureOf(RenderType type) {
        return Optional.ofNullable(setupOf(type).backrooms$textures().get(MAIN_TEXTURE))
                .map(binding -> ((TextureBindingAccessor) binding).backrooms$location());
    }

    static RenderType withTexture(RenderType type, Identifier texture) {
        RenderSetupAccessor vanilla = setupOf(type);
        RenderSetup.RenderSetupBuilder painted = RenderSetup.builder(type.pipeline())
                .setLayeringTransform(vanilla.backrooms$layeringTransform())
                .setTextureTransform(vanilla.backrooms$textureTransform())
                .setOutline(vanilla.backrooms$outlineProperty(), vanilla.backrooms$outlineTextureName())
                .setOitPipelines(vanilla.backrooms$oitPipelines());
        vanilla.backrooms$textures().forEach((name, binding) -> {
            TextureBindingAccessor bound = (TextureBindingAccessor) binding;
            painted.withTexture(name, name.equals(MAIN_TEXTURE) ? texture : bound.backrooms$location(), bound.backrooms$sampler());
        });
        copyFlags(type, vanilla, painted);
        return RenderTypeAccessor.backrooms$create(PAINTED, painted.createRenderSetup());
    }

    private static void copyFlags(RenderType type, RenderSetupAccessor vanilla, RenderSetup.RenderSetupBuilder painted) {
        if (vanilla.backrooms$useLightmap()) {
            painted.useLightmap();
        }
        if (vanilla.backrooms$useOverlay()) {
            painted.useOverlay();
        }
        if (type.affectsCrumbling()) {
            painted.affectsCrumbling();
        }
        if (type.sortOnUpload()) {
            painted.sortOnUpload();
        }
        if (type.forceSolidModelPhase()) {
            painted.withForcedSolidModelPhase();
        }
    }

    private static RenderSetupAccessor setupOf(RenderType type) {
        return (RenderSetupAccessor) (Object) ((RenderTypeAccessor) type).backrooms$setup();
    }
}
