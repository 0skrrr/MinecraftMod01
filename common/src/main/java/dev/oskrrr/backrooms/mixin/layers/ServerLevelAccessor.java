package dev.oskrrr.backrooms.mixin.layers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerLevel.class)
public interface ServerLevelAccessor {
    @Accessor("emptyTime")
    int backrooms$emptyTime();

    @Accessor("entityManager")
    PersistentEntitySectionManager<Entity> backrooms$entityManager();
}
