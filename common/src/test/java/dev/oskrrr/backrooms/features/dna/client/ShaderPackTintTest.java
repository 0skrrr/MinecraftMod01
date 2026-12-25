package dev.oskrrr.backrooms.features.dna.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShaderPackTintTest {
    private static final String ENTITIES = """
            #version 330 core
            #extension GL_ARB_shader_texture_lod : enable
            in vec4 iris_Color;
            in ivec2 iris_UV2;
            out vec4 colour;
            void main() {
            colour = (iris_Color * iris_ColorModulator);
            }
            """;
    private static final String TERRAIN = """
            #version 330 core
            in uvec4 a_LightAndData;
            in vec4 a_Color;
            vec4 _vert_color;
            void _vert_init() {
            _vert_color = a_Color;
            }
            """;
    private static final String SKY = """
            #version 330 core
            in vec4 iris_Color;
            void main() {
            colour = iris_Color;
            }
            """;

    @Test
    void entitiesTakeTheLightOfTheirPlace() {
        String tinted = ShaderPackTint.addTo("entities_solid", ENTITIES);
        assertTrue(tinted.contains("colour = (backrooms_tinted(iris_Color, vec2(iris_UV2)) * iris_ColorModulator);"));
    }

    @Test
    void terrainTakesTheLightOfItsPlace() {
        String tinted = ShaderPackTint.addTo("gbuffers_terrain", TERRAIN);
        assertTrue(tinted.contains("_vert_color = backrooms_tinted(a_Color, vec2(a_LightAndData.xy));"));
    }

    @Test
    void inputsKeepTheirNames() {
        assertTrue(ShaderPackTint.addTo("entities_solid", ENTITIES).contains("\nin vec4 iris_Color;\nin ivec2 iris_UV2;\n"));
        assertTrue(ShaderPackTint.addTo("gbuffers_terrain", TERRAIN).contains("\nin uvec4 a_LightAndData;\nin vec4 a_Color;\n"));
    }

    @Test
    void functionsComeAfterTheHeaderAndBeforeTheirUse() {
        String tinted = ShaderPackTint.addTo("entities_solid", ENTITIES);
        int definition = tinted.indexOf("vec4 backrooms_tinted(vec4 colour");
        assertTrue(tinted.startsWith("#version 330 core\n#extension GL_ARB_shader_texture_lod : enable\n"));
        assertTrue(definition > 0 && definition < tinted.indexOf("backrooms_tinted(iris_Color"));
    }

    @Test
    void everyLightIsAUniform() {
        String tinted = ShaderPackTint.addTo("entities_solid", ENTITIES);
        assertTrue(tinted.contains("uniform vec3 " + ShaderPackTint.USUAL_DARKNESS + ";"));
        assertTrue(tinted.contains("uniform vec4 " + ShaderPackTint.USUAL_LAMPS + ";"));
        assertTrue(tinted.contains("uniform vec3 " + ShaderPackTint.DARKNESS + ";"));
        assertTrue(tinted.contains("uniform vec4 " + ShaderPackTint.LAMPS + ";"));
        assertTrue(tinted.contains("uniform vec3 " + ShaderPackTint.SKY + ";"));
    }

    @Test
    void thingsWithoutBlockLightStayAsTheyAre() {
        assertEquals(SKY, ShaderPackTint.addTo("sky_basic", SKY));
        assertFalse(ShaderPackTint.addTo("clouds", SKY).contains("backrooms_"));
    }

    @Test
    void shadowsStayAsTheyAre() {
        assertEquals(ENTITIES, ShaderPackTint.addTo("shadow_entities_cutout", ENTITIES));
        assertEquals(TERRAIN, ShaderPackTint.addTo("shadow", TERRAIN));
    }
}
