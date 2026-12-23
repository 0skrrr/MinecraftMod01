package dev.oskrrr.backrooms.mixin.dna.client;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RenderType.class)
public interface RenderTypeAccessor {
    @Accessor("state")
    RenderSetup backrooms$setup();

    @Invoker("create")
    static RenderType backrooms$create(String name, RenderSetup setup) {
        throw new AssertionError();
    }
}
