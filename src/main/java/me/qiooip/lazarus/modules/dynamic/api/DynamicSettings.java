package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World.Environment;

import java.util.List;
import java.util.Set;

public interface DynamicSettings {

    boolean reducedDurabilityLossEnabled();

    Set<Material> reducedDurabilityMaterials();

    int reducedDurabilityPercentage();

    boolean removeEmptyBottleOnPotionUse();

    boolean denySpawnerPlaceNether();

    boolean denySpawnerPlaceEnd();

    boolean denySpawnerBreakNether();

    boolean denySpawnerBreakEnd();

    boolean disableBedBombing();

    boolean disableCreeperPlayerTargeting();

    boolean removeStrengthOnEndEnter();

    boolean disableExplosionsBlockDamage();

    boolean lightningEffectOnDeath();

    boolean joinWelcomeMessageEnabled();

    boolean vanishOnJoinEnabled();

    int commandsCooldown();

    boolean bungeeEnabled();

    boolean sendToHubOnKickEnabled();

    List<String> sendToHubOnKickHubs();

    Location worldSpawn(Environment environment);
}
