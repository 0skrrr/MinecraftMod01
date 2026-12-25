package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.WorldBehaviours;
import dev.oskrrr.backrooms.features.dna.WorldColour;
import net.minecraft.client.renderer.state.LightmapRenderState;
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
                withoutDna(level, WorldColour.GLOW, lightmap.ambientColor),
                withoutDna(level, WorldColour.TORCHES, lightmap.blockLightTint));
    }

    public static void rememberShown(LightmapRenderState lightmap) {
        shown = LightColours.of(lightmap);
    }

    private static Vector3fc withoutDna(Level level, WorldColour colour, Vector3fc current) {
        return WorldBehaviours.surroundings(level).contains(colour.attribute()) ? colour.in(level.dimensionType()) : current;
    }
}
