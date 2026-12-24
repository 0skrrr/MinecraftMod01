package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;

public final class SteadyLights {
    public static final String NEIGHBOUR_IN_FILE = "hideLightningFlashes";
    public static final String NAME_IN_FILE = "backroomsSteadyLights";
    public static final OptionInstance<Boolean> OPTION = OptionInstance.createBoolean(
            "backrooms.lamps.option.steadyLights",
            OptionInstance.cachedConstantTooltip(Component.translatable("backrooms.lamps.option.steadyLights.tooltip")),
            false);

    private SteadyLights() {
    }

    static boolean areWanted(Minecraft minecraft) {
        return OPTION.get() || minecraft.options.hideLightningFlash().get();
    }
}
