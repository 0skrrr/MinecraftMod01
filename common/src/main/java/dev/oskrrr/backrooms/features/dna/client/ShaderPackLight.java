package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.joml.Vector3fc;

public final class ShaderPackLight {
    private static volatile LightColours usual = LightColours.NONE;
    private static volatile LightColours shown = LightColours.NONE;

    private ShaderPackLight() {
    }

    public static LightColours usual() {
        return usual;
    }

    public static LightColours shown() {
        return shown;
    }

    public static void rememberUsual(LightmapRenderState lightmap, Level level) {
        usual = LightColours.of(
                lightmap,
                withoutDna(level, EnvironmentAttributes.AMBIENT_LIGHT_COLOR, lightmap.ambientColor),
                withoutDna(level, EnvironmentAttributes.BLOCK_LIGHT_TINT, lightmap.blockLightTint));
    }

    public static void rememberShown(LightmapRenderState lightmap) {
        shown = LightColours.of(lightmap);
    }

    private static Vector3fc withoutDna(Level level, EnvironmentAttribute<Integer> attribute, Vector3fc current) {
        if (!WorldBehaviours.surroundings(level).contains(attribute)) {
            return current;
        }
        return ARGB.vector3fFromRGB24(level.dimensionType().attributes().applyModifier(attribute, attribute.defaultValue()));
    }
}
