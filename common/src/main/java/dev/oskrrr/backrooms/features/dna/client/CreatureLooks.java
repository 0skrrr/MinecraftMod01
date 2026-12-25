package dev.oskrrr.backrooms.features.dna.client;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import dev.oskrrr.backrooms.features.dna.Anatomy;
import dev.oskrrr.backrooms.features.dna.BodyShape;
import dev.oskrrr.backrooms.features.dna.ItemVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import dev.oskrrr.backrooms.features.dna.Version;
import dev.oskrrr.backrooms.features.dna.VersionedEntity;
import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public final class CreatureLooks {
    private static final int REMEMBERED_SHAPES = 1024;

    private static final LoadingCache<ShapeKey, BodyShape> SHAPES = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_SHAPES)
            .build(CacheLoader.from(key -> key.anatomy().shapeOf(key.version(), key.seed())));

    private static @Nullable DrawnCreature drawn;
    private static Version skin = Version.VANILLA;
    private static @Nullable Dye dye;

    private CreatureLooks() {
    }

    public static void draw(EntityRenderState state, Runnable vanilla) {
        BlockGetter level = Minecraft.getInstance().level;
        Version version = ((VersionedEntity) state).backrooms$version();
        if (level == null || version.equals(Version.VANILLA) || state.entityType == VanillaCreatures.ENDER_DRAGON) {
            vanilla.run();
            return;
        }
        DrawnCreature outer = drawn;
        DrawnCreature current = new DrawnCreature(state.entityType, version, LevelDna.of(level).seed());
        drawn = current;
        try {
            drawInSkin(version, dye, () -> {
                vanilla.run();
                return state;
            });
        } finally {
            current.letGo();
            drawn = outer;
        }
    }

    public static <R> R drawWorn(ItemStack item, Supplier<R> vanilla) {
        return drawInSkin(ItemVersions.of(item), null, vanilla);
    }

    public static void drawInColoursOf(Look look, EntityRenderState state, Runnable vanilla) {
        dye = look.dye();
        try {
            draw(state, vanilla);
        } finally {
            dye = null;
        }
    }

    private static <R> R drawInSkin(Version version, @Nullable Dye colours, Supplier<R> vanilla) {
        Version skinBefore = skin;
        Dye dyeBefore = dye;
        skin = version;
        dye = colours;
        try {
            return vanilla.get();
        } finally {
            skin = skinBefore;
            dye = dyeBefore;
        }
    }

    public static void holdPose(Model<?> model) {
        if (drawn != null) {
            drawn.hold(model);
        }
    }

    public static BodyShape shapeOf(Model<?> model) {
        return drawn != null && model instanceof EntityModel<?> ? drawn.shapeFirstSeenOn(model) : BodyShape.VANILLA;
    }

    public static RenderType paint(Model<?> model, RenderType type) {
        BlockGetter level = Minecraft.getInstance().level;
        boolean isUnchanged = level == null || skin.equals(Version.VANILLA) || !(model instanceof EntityModel<?>);
        return isUnchanged ? type : PaintedSkins.paint(type, new Paint(skin, LevelDna.of(level).seed(), dye));
    }

    static BodyShape shapeOf(Anatomy anatomy, Version version, long seed) {
        return SHAPES.getUnchecked(new ShapeKey(anatomy, version, seed));
    }

    private record ShapeKey(Anatomy anatomy, Version version, long seed) {
    }
}
