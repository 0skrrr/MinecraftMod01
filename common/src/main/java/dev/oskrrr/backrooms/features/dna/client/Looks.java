package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.shared.game.client.ClientGame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class Looks {
    private static final long MILLIS_BETWEEN_REBUILDS = 60_000L;

    private static final Map<Identifier, PaintedSprites> SPRITES_BY_ATLAS = new ConcurrentHashMap<>();
    private static final Map<Key, Look> LOOKS = new ConcurrentHashMap<>();
    private static long lastRebuild = -MILLIS_BETWEEN_REBUILDS;

    private Looks() {
    }

    public static Optional<Look> at(BlockGetter blocks, BlockPos pos) {
        LevelDna dna = LevelDna.of(blocks);
        return of(dna, dna.versionAt(pos));
    }

    public static Optional<Look> ofFluidAt(BlockGetter blocks, BlockPos pos, BlockState state) {
        LevelDna dna = LevelDna.of(blocks);
        return of(dna, dna.contentVersionAt(pos, state));
    }

    public static Optional<Look> of(Version version) {
        BlockGetter level = Minecraft.getInstance().level;
        return level == null ? Optional.empty() : of(LevelDna.of(level), version);
    }

    public static BlockStateModel paint(BlockStateModel model, Optional<Look> look) {
        return look.<BlockStateModel>map(present -> new PaintedModel(model, present)).orElse(model);
    }

    public static Optional<Look> of(LevelDna dna, Version version) {
        return version.equals(Version.VANILLA)
                ? Optional.empty()
                : Optional.of(LOOKS.computeIfAbsent(new Key(version, dna.seed(), null), key -> new Look(key.version(), key.seed(), null)));
    }

    public static Look inColoursOf(Block source, LevelDna dna, Version version) {
        Key key = new Key(version, dna.seed(), source);
        Look known = LOOKS.get(key);
        return known == null ? dyeOf(source).map(dye -> LOOKS.computeIfAbsent(key, _ -> new Look(version, dna.seed(), dye)))
                .orElseGet(() -> new Look(version, dna.seed(), null)) : known;
    }

    private static Optional<Dye> dyeOf(Block source) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getBlockStateModelSet()
                .getParticleMaterial(source.defaultBlockState()).sprite();
        return Optional.ofNullable(SPRITES_BY_ATLAS.get(sprite.atlasLocation()))
                .flatMap(sprites -> sprites.paletteOf(sprite)).map(palette -> new Dye(source, palette));
    }

    static TextureAtlasSprite paint(TextureAtlasSprite sprite, Paint paint) {
        PaintedSprites sprites = SPRITES_BY_ATLAS.get(sprite.atlasLocation());
        return sprites == null || sprite instanceof PaintedSprite ? sprite : sprites.paint(sprite, paint);
    }

    public static void onAtlasReady(Identifier atlas, PaintedSprites sprites) {
        SPRITES_BY_ATLAS.put(atlas, sprites);
        LOOKS.clear();
    }

    public static void onAtlasGone(Identifier atlas) {
        PaintedSprites sprites = SPRITES_BY_ATLAS.remove(atlas);
        if (sprites != null) {
            sprites.close();
        }
    }

    public static void showWaiting() {
        SPRITES_BY_ATLAS.values().forEach(PaintedSprites::showWaiting);
    }

    public static void forgetAll() {
        SPRITES_BY_ATLAS.values().forEach(PaintedSprites::forgetAll);
        LOOKS.clear();
    }

    public static void rebuildWhenFull(Minecraft minecraft) {
        if (SPRITES_BY_ATLAS.values().stream().noneMatch(PaintedSprites::isFull)) {
            return;
        }
        long now = Util.getMillis();
        if (now - lastRebuild >= MILLIS_BETWEEN_REBUILDS) {
            lastRebuild = now;
            ClientGame.redrawWorld(minecraft);
        }
    }

    private record Key(Version version, long seed, @Nullable Block colours) {
    }
}
