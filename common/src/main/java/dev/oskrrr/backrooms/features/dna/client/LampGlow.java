package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.Lamp;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.shared.game.client.ClientGame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import org.joml.Vector3fc;

public final class LampGlow {
    private static final float ADAPTATION = 0.15F;

    private GlowMix shown = GlowMix.USUAL;
    private float strength = 1.0F;

    public void tick(Minecraft minecraft) {
        if (minecraft.level == null) {
            shown = GlowMix.USUAL;
            strength = 1.0F;
            return;
        }
        GlowMix around = mixAround(minecraft.level, ClientGame.eyeOf(minecraft));
        shown = shown.towards(around, ADAPTATION);
        strength = SteadyLights.areWanted(minecraft) ? 1.0F : around.strength();
    }

    public float strengthen(float vanilla) {
        return vanilla * strength;
    }

    public Vector3fc tint(Vector3fc usual) {
        return shown.over(usual);
    }

    private static GlowMix mixAround(ClientLevel level, BlockPos eye) {
        LevelDna dna = LevelDna.of(level);
        int brightness = level.getBrightness(LightLayer.BLOCK, eye);
        GlowMix.Builder mix = new GlowMix.Builder();
        for (Lamp lamp : dna.lamps().around(eye)) {
            int distance = lamp.pos().distManhattan(eye);
            if (distance >= LightEngine.MAX_LEVEL) {
                continue;
            }
            BlockState state = level.getBlockState(lamp.pos());
            int arriving = dna.lightEmissionAt(lamp.pos(), state, state.getLightEmission()) - distance;
            if (arriving > 0 && arriving <= brightness) {
                mix.add(arriving, lamp.habits().colour(), lamp.strength(level.getGameTime()));
            }
        }
        return mix.build();
    }
}
