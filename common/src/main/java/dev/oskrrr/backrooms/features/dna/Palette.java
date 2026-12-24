package dev.oskrrr.backrooms.features.dna;

import java.util.Comparator;
import java.util.stream.IntStream;

public final class Palette {
    private static final int SHADES = 256;
    private static final int CHANNEL_BITS = 8;
    private static final int CHANNEL_MAX = 0xFF;
    private static final int COLOUR_BITS = 24;
    private static final int RED_SHARE = 299;
    private static final int GREEN_SHARE = 587;
    private static final int BLUE_SHARE = 114;
    private static final int ALL_SHARES = RED_SHARE + GREEN_SHARE + BLUE_SHARE;

    private final int[] colours;
    private final int brightness;

    private Palette(int[] colours) {
        this.colours = colours;
        this.brightness = averageShade(IntStream.of(colours));
    }

    public static Palette of(Picture picture) {
        return new Palette(picture.visiblePixels().boxed()
                .sorted(Comparator.<Integer>comparingInt(Palette::shadeOf).thenComparing(Comparator.naturalOrder()))
                .mapToInt(Integer::intValue).toArray());
    }

    public Picture putOn(Picture pattern) {
        int[] colourOfShade = coloursFor(pattern);
        return colours.length == 0 ? pattern : pattern.recoloured(pixel -> colourOfShade[shadeOf(pixel)]);
    }

    private int[] coloursFor(Picture pattern) {
        int usualShade = averageShade(pattern.visiblePixels());
        int[] pixelsOfShade = new int[SHADES];
        pattern.visiblePixels().forEach(pixel -> pixelsOfShade[shadeOf(pixel)]++);
        int[] result = new int[SHADES];
        long all = Math.max(1, IntStream.of(pixelsOfShade).sum());
        long darker = 0;
        for (int shade = 0; shade < SHADES && colours.length > 0; shade++) {
            long place = (2 * darker + pixelsOfShade[shade]) * colours.length / (2 * all);
            result[shade] = lit(colours[(int) Math.min(place, colours.length - 1)], brightness + shade - usualShade);
            darker += pixelsOfShade[shade];
        }
        return result;
    }

    private static int lit(int colour, int wantedShade) {
        int change = (wantedShade - shadeOf(colour)) / 2;
        int lit = 0;
        for (int shift = 0; shift < COLOUR_BITS; shift += CHANNEL_BITS) {
            lit |= Math.clamp((colour >> shift & CHANNEL_MAX) + change, 0, CHANNEL_MAX) << shift;
        }
        return lit;
    }

    private static int averageShade(IntStream pixels) {
        return (int) Math.round(pixels.map(Palette::shadeOf).average().orElse(0.0));
    }

    private static int shadeOf(int pixel) {
        int red = pixel >> 2 * CHANNEL_BITS & CHANNEL_MAX;
        int green = pixel >> CHANNEL_BITS & CHANNEL_MAX;
        int blue = pixel & CHANNEL_MAX;
        return (red * RED_SHARE + green * GREEN_SHARE + blue * BLUE_SHARE) / ALL_SHARES;
    }
}
