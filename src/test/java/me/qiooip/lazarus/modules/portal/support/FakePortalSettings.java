package me.qiooip.lazarus.modules.portal.support;

import me.qiooip.lazarus.modules.portal.api.PortalSettings;
import org.bukkit.Location;

public final class FakePortalSettings implements PortalSettings {

    public boolean translationEnabled = true;
    public int translationValue = 2;
    public Location endSpawn;
    public Location endExit;
    public Location netherSpawn;
    public Location netherExit;

    @Override
    public boolean netherTranslationEnabled() {
        return this.translationEnabled;
    }

    @Override
    public int netherTranslationValue() {
        return this.translationValue;
    }

    @Override
    public Location endSpawn() {
        return this.endSpawn;
    }

    @Override
    public Location endExit() {
        return this.endExit;
    }

    @Override
    public Location netherSpawn() {
        return this.netherSpawn;
    }

    @Override
    public Location netherExit() {
        return this.netherExit;
    }
}
