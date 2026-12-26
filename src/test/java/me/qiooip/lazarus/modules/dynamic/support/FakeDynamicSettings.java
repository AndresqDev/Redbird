package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World.Environment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FakeDynamicSettings implements DynamicSettings {

    public boolean reducedDurabilityLossEnabled = true;
    public Set<Material> reducedDurabilityMaterials = EnumSet.noneOf(Material.class);
    public int reducedDurabilityPercentage = 30;
    public boolean removeEmptyBottleOnPotionUse;
    public boolean denySpawnerPlaceNether;
    public boolean denySpawnerPlaceEnd;
    public boolean denySpawnerBreakNether;
    public boolean denySpawnerBreakEnd;
    public boolean disableBedBombing;
    public boolean disableCreeperPlayerTargeting;
    public boolean removeStrengthOnEndEnter;
    public boolean disableExplosionsBlockDamage;
    public boolean lightningEffectOnDeath;
    public boolean joinWelcomeMessageEnabled;
    public boolean vanishOnJoinEnabled;
    public int commandsCooldown;
    public boolean bungeeEnabled;
    public boolean sendToHubOnKickEnabled;
    public List<String> sendToHubOnKickHubs = new ArrayList<>();
    public final Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
    public int reducedEnabledCalls;
    public int removeBottleCalls;
    public int bedBombingCalls;
    public int creeperCalls;
    public int removeStrengthCalls;
    public int commandsCooldownCalls;
    public int bungeeCalls;
    public int sendToHubEnabledCalls;
    public int sendToHubHubsCalls;
    public int joinWelcomeCalls;
    public int vanishOnJoinCalls;
    public int explosionsCalls;
    public int lightningCalls;

    @Override public boolean reducedDurabilityLossEnabled() { this.reducedEnabledCalls++; return this.reducedDurabilityLossEnabled; }
    @Override public Set<Material> reducedDurabilityMaterials() { return this.reducedDurabilityMaterials; }
    @Override public int reducedDurabilityPercentage() { return this.reducedDurabilityPercentage; }
    @Override public boolean removeEmptyBottleOnPotionUse() { this.removeBottleCalls++; return this.removeEmptyBottleOnPotionUse; }
    @Override public boolean denySpawnerPlaceNether() { return this.denySpawnerPlaceNether; }
    @Override public boolean denySpawnerPlaceEnd() { return this.denySpawnerPlaceEnd; }
    @Override public boolean denySpawnerBreakNether() { return this.denySpawnerBreakNether; }
    @Override public boolean denySpawnerBreakEnd() { return this.denySpawnerBreakEnd; }
    @Override public boolean disableBedBombing() { this.bedBombingCalls++; return this.disableBedBombing; }
    @Override public boolean disableCreeperPlayerTargeting() { this.creeperCalls++; return this.disableCreeperPlayerTargeting; }
    @Override public boolean removeStrengthOnEndEnter() { this.removeStrengthCalls++; return this.removeStrengthOnEndEnter; }
    @Override public boolean disableExplosionsBlockDamage() { this.explosionsCalls++; return this.disableExplosionsBlockDamage; }
    @Override public boolean lightningEffectOnDeath() { this.lightningCalls++; return this.lightningEffectOnDeath; }
    @Override public boolean joinWelcomeMessageEnabled() { this.joinWelcomeCalls++; return this.joinWelcomeMessageEnabled; }
    @Override public boolean vanishOnJoinEnabled() { this.vanishOnJoinCalls++; return this.vanishOnJoinEnabled; }
    @Override public int commandsCooldown() { this.commandsCooldownCalls++; return this.commandsCooldown; }
    @Override public boolean bungeeEnabled() { this.bungeeCalls++; return this.bungeeEnabled; }
    @Override public boolean sendToHubOnKickEnabled() { this.sendToHubEnabledCalls++; return this.sendToHubOnKickEnabled; }
    @Override public List<String> sendToHubOnKickHubs() { this.sendToHubHubsCalls++; return this.sendToHubOnKickHubs; }
    @Override public Location worldSpawn(Environment environment) { return this.spawns.get(environment); }
}
