package dev.oskrrr.backrooms.features.minds;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public record Mind(Set<Drive> lostDrives, Map<Drive, Urge> urges, Map<Terrain, Attitude> attitudes, Map<PathType, Float> costs, int extraDrop) {
    public static final Mind VANILLA = of(Set.of(), Map.of(), Map.of(), 0);

    public static Mind of(Set<Drive> lostDrives, Map<Drive, Urge> urges, Map<Terrain, Attitude> attitudes, int extraDrop) {
        return new Mind(
                Sets.immutableEnumSet(lostDrives), Maps.immutableEnumMap(urges), Maps.immutableEnumMap(attitudes),
                Maps.immutableEnumMap(costsOf(attitudes)), extraDrop);
    }

    public static Mind of(LivingEntity entity) {
        return entity instanceof MindedMob mob ? mob.backrooms$mind() : VANILLA;
    }

    private static Map<PathType, Float> costsOf(Map<Terrain, Attitude> attitudes) {
        Map<PathType, Float> costs = new EnumMap<>(PathType.class);
        attitudes.forEach((terrain, attitude) -> attitude.cost().ifPresent(
                cost -> terrain.pathTypes().forEach(pathType -> costs.put(pathType, (float) cost))));
        return costs;
    }

    public boolean stillDoes(Class<?> action) {
        return lostDrives.isEmpty() || Drive.behind(action).filter(lostDrives::contains).isEmpty();
    }

    public boolean stillDoes(Activity activity) {
        return lostDrives.stream().noneMatch(drive -> drive.leadsTo(activity));
    }

    public float costOf(PathType pathType, float vanilla) {
        return costs.isEmpty() ? vanilla : costs.getOrDefault(pathType, vanilla);
    }

    public int deepestDrop(int vanilla) {
        return Math.max(0, vanilla + extraDrop);
    }

    public boolean opensDoors() {
        return attitudes.get(Terrain.DOORS) == Attitude.OPENS;
    }

    public boolean forgotDoors() {
        return attitudes.get(Terrain.DOORS) == Attitude.IGNORES;
    }
}
