package dev.oskrrr.backrooms.features.dna;

import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector3fc;

public record WorldColour(EnvironmentAttribute<Integer> attribute) {
    public static final WorldColour GLOW = new WorldColour(EnvironmentAttributes.AMBIENT_LIGHT_COLOR);
    public static final WorldColour TORCHES = new WorldColour(EnvironmentAttributes.BLOCK_LIGHT_TINT);
    public static final WorldColour FOG = new WorldColour(EnvironmentAttributes.FOG_COLOR);

    int in(Place place) {
        return place.valueOf(attribute);
    }

    void change(EnvironmentAttributeMap.Builder surroundings, int colour) {
        surroundings.set(attribute, ARGB.opaque(colour));
    }

    public Vector3fc in(DimensionType dimension) {
        return ARGB.vector3fFromRGB24(dimension.attributes().applyModifier(attribute, attribute.defaultValue()));
    }
}
