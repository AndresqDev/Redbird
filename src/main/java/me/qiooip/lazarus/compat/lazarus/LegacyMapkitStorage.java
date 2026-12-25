package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.mapkit.api.MapkitStorage;

public final class LegacyMapkitStorage implements MapkitStorage {

    @Override
    public String load() {
        return Lazarus.getInstance().getUtilitiesFile().getString("MAPKIT_ITEMS");
    }

    @Override
    public void save(String contents) {
        ConfigFile utilitiesFile = Lazarus.getInstance().getUtilitiesFile();
        utilitiesFile.set("MAPKIT_ITEMS", contents);
        utilitiesFile.save();
    }
}
