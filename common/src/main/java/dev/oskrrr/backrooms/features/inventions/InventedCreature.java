package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.features.dna.EntityVersions;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;

import java.util.Optional;

public final class InventedCreature extends PathfinderMob implements Inventable {
    private static final double SPEED = 0.25;
    private static final double BITE = 2.0;
    private static final int EXPERIENCE = 3;
    private static final int FLOATING = 0;
    private static final int STROLLING = 7;
    private static final int LOOKING_AROUND = 8;

    InventedCreature(EntityType<? extends InventedCreature> type, Level level) {
        super(type, level);
        xpReward = EXPERIENCE;
        refreshDimensions();
    }

    static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MOVEMENT_SPEED, SPEED).add(Attributes.ATTACK_DAMAGE, BITE);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(FLOATING, new FloatGoal(this));
        goalSelector.addGoal(STROLLING, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(LOOKING_AROUND, new RandomLookAroundGoal(this));
    }

    public Optional<CreatureInvention> invention() {
        return LevelDna.of(level()).inventionsOf(EntityVersions.of(this)).creatureOf(getType());
    }

    @Override
    public void tick() {
        super.tick();
        boolean isFirstTick = tickCount == 1;
        if (isFirstTick && !level().isClientSide() && invention().isEmpty()) {
            discard();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return invention().map(invention -> invention.body().getDimensions()).orElseGet(() -> super.getDefaultDimensions(pose));
    }

    @Override
    protected Component getTypeName() {
        return invention().map(CreatureInvention::name).orElseGet(super::getTypeName);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }
}
