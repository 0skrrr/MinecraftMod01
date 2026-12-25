package dev.oskrrr.backrooms.features.dna;

import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector3fc;

public record WorldColour(EnvironmentAttribute<Vector3fc> attribute) {
    public static final WorldColour GLOW = new WorldColour(EnvironmentAttributes.AMBIENT_LIGHT_COLOR);
    public static final WorldColour TORCHES = new WorldColour(EnvironmentAttributes.BLOCK_LIGHT_TINT);
    public static final WorldColour FOG = new WorldColour(EnvironmentAttributes.FOG_COLOR);

    int in(Place place) {
        return ARGB.colorFromVector3f(place.valueOf(attribute));
    }

    void change(EnvironmentAttributeMap.Builder surroundings, int colour) {
        surroundings.set(attribute, ARGB.vector3fFromRGB24(colour));
    }

    public Vector3fc in(DimensionType dimension) {
        return dimension.attributes().applyModifier(attribute, attribute.defaultValue());
    }
}
