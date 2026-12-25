package me.qiooip.lazarus.modules.portal.api;

import org.bukkit.Location;

public interface PortalSettings {

    boolean netherTranslationEnabled();

    int netherTranslationValue();

    Location endSpawn();

    Location endExit();

    Location netherSpawn();

    Location netherExit();
}
