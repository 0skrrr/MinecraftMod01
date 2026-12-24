package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.regex.Pattern;

record SkinKey(Identifier texture, Paint paint) {
    private static final Pattern NOT_IN_A_PATH = Pattern.compile("[^a-z0-9_/-]");
    private static final String OWN_COLOURS = "own";

    Identifier paintedId() {
        String version = asPath(paint.version().toString());
        String colours = paint.dye() == null ? OWN_COLOURS : asPath(BuiltInRegistries.BLOCK.getKey(paint.dye().source()).toString());
        return Constants.id("painted/" + Long.toHexString(paint.seed()) + "/" + version + "/" + colours + "/" + texture.getNamespace() + "/" + texture.getPath());
    }

    private static String asPath(String name) {
        return NOT_IN_A_PATH.matcher(name).replaceAll(symbol -> "." + Integer.toHexString(symbol.group().charAt(0)));
    }
}
