package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.dynamic.api.DynamicSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World.Environment;
import org.spigotmc.SpigotConfig;

import java.util.List;
import java.util.Set;

public final class LegacyDynamicSettings implements DynamicSettings {

    @Override
    public boolean reducedDurabilityLossEnabled() {
        return Config.REDUCED_DURABILITY_LOSS_ENABLED;
    }

    @Override
    public Set<Material> reducedDurabilityMaterials() {
        return Config.REDUCED_DURABILITY_LOSS_MATERIALS;
    }

    @Override
    public int reducedDurabilityPercentage() {
        return Config.REDUCED_DURABILITY_LOSS_PERCENTAGE;
    }

    @Override
    public boolean removeEmptyBottleOnPotionUse() {
        return Config.REMOVE_EMPTY_BOTTLE_ON_POTION_USE;
    }

    @Override
    public boolean denySpawnerPlaceNether() {
        return Config.DENY_SPAWNER_PLACE_IN_NETHER;
    }

    @Override
    public boolean denySpawnerPlaceEnd() {
        return Config.DENY_SPAWNER_PLACE_IN_END;
    }

    @Override
    public boolean denySpawnerBreakNether() {
        return Config.DENY_SPAWNER_BREAK_IN_NETHER;
    }

    @Override
    public boolean denySpawnerBreakEnd() {
        return Config.DENY_SPAWNER_BREAK_IN_END;
    }

    @Override
    public boolean disableBedBombing() {
        return Config.DISABLE_BED_BOMBING;
    }

    @Override
    public boolean disableCreeperPlayerTargeting() {
        return Config.DISABLE_CREEPER_PLAYER_TARGETING;
    }

    @Override
    public boolean removeStrengthOnEndEnter() {
        return Config.REMOVE_STRENGTH_ON_END_ENTER;
    }

    @Override
    public boolean disableExplosionsBlockDamage() {
        return Config.DISABLE_EXPLOSIONS_BLOCK_DAMAGE;
    }

    @Override
    public boolean lightningEffectOnDeath() {
        return Config.LIGHTNING_EFFECT_ON_DEATH;
    }

    @Override
    public boolean joinWelcomeMessageEnabled() {
        return Config.JOIN_WELCOME_MESSAGE_ENABLED;
    }

    @Override
    public boolean vanishOnJoinEnabled() {
        return Config.VANISH_ON_JOIN_ENABLED;
    }

    @Override
    public int commandsCooldown() {
        return Config.COMMANDS_COOLDOWN;
    }

    @Override
    public boolean bungeeEnabled() {
        return SpigotConfig.bungee;
    }

    @Override
    public boolean sendToHubOnKickEnabled() {
        return Config.SEND_TO_HUB_ON_KICK_ENABLED;
    }

    @Override
    public List<String> sendToHubOnKickHubs() {
        return Config.SEND_TO_HUB_ON_KICK_HUBS;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return Config.WORLD_SPAWNS.get(environment);
    }
}
