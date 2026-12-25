package dev.oskrrr.backrooms.shared.game;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;

import java.util.Optional;

public final class SavedCreatures {
    private SavedCreatures() {
    }

    public static Optional<Entity> load(ValueInput data, Level level) {
        return EntityType.create(data, level, new EntitySpawnRequest(EntitySpawnReason.LOAD, false));
    }
}
