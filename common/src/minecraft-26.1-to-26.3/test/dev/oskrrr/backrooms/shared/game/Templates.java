package dev.oskrrr.backrooms.shared.game;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class Templates {
    private Templates() {
    }

    public static StructureTemplate load(CompoundTag piece) {
        StructureTemplate template = new StructureTemplate();
        template.load(BuiltInRegistries.BLOCK, piece);
        return template;
    }
}
