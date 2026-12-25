package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarSettings;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacyCrowbarSettings implements CrowbarSettings {

    @Override
    public ItemStack item() {
        return Config.CROWBAR_ITEM;
    }

    @Override
    public String name() {
        return Config.CROWBAR_NAME;
    }

    @Override
    public List<String> lore() {
        return Config.CROWBAR_LORE;
    }

    @Override
    public int spawnerUses() {
        return Config.CROWBAR_SPAWNER_USES;
    }

    @Override
    public int portalUses() {
        return Config.CROWBAR_PORTAL_USES;
    }

    @Override
    public String spawnerNameColor() {
        return Config.CROWBAR_SPAWNER_NAME_COLOR;
    }

    @Override
    public boolean disableInWarzone() {
        return Config.CROWBAR_DISABLE_IN_WARZONE;
    }
}
