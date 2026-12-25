package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.portal.api.PortalSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;

public final class LegacyPortalSettings implements PortalSettings {

    @Override
    public boolean netherTranslationEnabled() {
        return Config.NETHER_PORTAL_TRANSLATION_ENABLED;
    }

    @Override
    public int netherTranslationValue() {
        return Config.NETHER_PORTAL_TRANSLATION_VALUE;
    }

    @Override
    public Location endSpawn() {
        return Config.WORLD_SPAWNS.get(Environment.THE_END);
    }

    @Override
    public Location endExit() {
        return Config.WORLD_EXITS.get(Environment.THE_END);
    }

    @Override
    public Location netherSpawn() {
        return Config.WORLD_SPAWNS.get(Environment.NETHER);
    }

    @Override
    public Location netherExit() {
        return Config.WORLD_EXITS.get(Environment.NETHER);
    }
}
