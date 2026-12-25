package dev.oskrrr.backrooms.features.dna.client;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ShaderPackTint {
    public static final String USUAL_DARKNESS = "backrooms_usualDarkness";
    public static final String USUAL_LAMPS = "backrooms_usualLamps";
    public static final String DARKNESS = "backrooms_darkness";
    public static final String LAMPS = "backrooms_lamps";
    public static final String SKY = "backrooms_sky";

    private static final String SHADOW_PROGRAMS = "shadow";
    private static final List<VertexInputs> KNOWN_INPUTS = List.of(
            new VertexInputs("iris_Color", "ivec2 iris_UV2", "iris_UV2"),
            new VertexInputs("a_Color", "uvec4 a_LightAndData", "a_LightAndData.xy"));
    private static final Pattern HEADER = Pattern.compile("\\A(?:\\s*(?:#(?:version|extension)|//)[^\\n]*\\n)*");
    private static final String FUNCTIONS = """
            uniform vec3 backrooms_usualDarkness;
            uniform vec4 backrooms_usualLamps;
            uniform vec3 backrooms_darkness;
            uniform vec4 backrooms_lamps;
            uniform vec3 backrooms_sky;
            float backrooms_brightness(float level) {
                return level / (4.0 - 3.0 * level);
            }
            vec3 backrooms_light(vec3 darkness, vec4 lamps, vec2 levels) {
                float whiteness = 0.9 * (2.0 * levels.x - 1.0) * (2.0 * levels.x - 1.0);
                vec3 lampLight = mix(lamps.rgb, vec3(1.0), whiteness) * lamps.a * backrooms_brightness(levels.x);
                return min(darkness + lampLight + backrooms_sky * backrooms_brightness(levels.y), vec3(1.0));
            }
            vec4 backrooms_tinted(vec4 colour, vec2 lightCoordinates) {
                const float DIMMEST_LIGHT = 0.04;
                vec2 levels = clamp(lightCoordinates / 240.0, 0.0, 1.0);
                vec3 usual = backrooms_light(backrooms_usualDarkness, backrooms_usualLamps, levels) + DIMMEST_LIGHT;
                vec3 shown = backrooms_light(backrooms_darkness, backrooms_lamps, levels) + DIMMEST_LIGHT;
                vec3 tint = shown / usual;
                float strongest = max(max(tint.r, tint.g), tint.b);
                return vec4(colour.rgb * tint / max(strongest, 1.0), colour.a);
            }
            """;

    private ShaderPackTint() {
    }

    public static String addTo(String programName, String vertexShader) {
        if (programName.startsWith(SHADOW_PROGRAMS)) {
            return vertexShader;
        }
        return KNOWN_INPUTS.stream()
                .filter(inputs -> inputs.areIn(vertexShader))
                .findFirst()
                .map(inputs -> withFunctions(inputs.tintedIn(vertexShader)))
                .orElse(vertexShader);
    }

    private static String withFunctions(String shader) {
        Matcher header = HEADER.matcher(shader);
        int end = header.lookingAt() ? header.end() : 0;
        return shader.substring(0, end) + FUNCTIONS + shader.substring(end);
    }

    private record VertexInputs(Pattern colourInput, Pattern colourUse, Pattern lightInput, String tinted) {
        VertexInputs(String colour, String lightDeclaration, String light) {
            this(
                    Pattern.compile("\\bin vec4 " + colour + "\\b"),
                    Pattern.compile("(?<!\\bin vec4 )\\b" + colour + "\\b"),
                    Pattern.compile("\\bin " + lightDeclaration + "\\b"),
                    "backrooms_tinted(" + colour + ", vec2(" + light + "))");
        }

        boolean areIn(String shader) {
            return colourInput.matcher(shader).find() && lightInput.matcher(shader).find();
        }

        String tintedIn(String shader) {
            return colourUse.matcher(shader).replaceAll(Matcher.quoteReplacement(tinted));
        }
    }
}
