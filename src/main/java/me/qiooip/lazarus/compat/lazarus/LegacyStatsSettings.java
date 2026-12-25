package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.stats.api.StatsItemTemplate;
import me.qiooip.lazarus.modules.stats.api.StatsSettings;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public final class LegacyStatsSettings implements StatsSettings {

    @Override
    public String inventoryName() {
        return Config.STATS_INVENTORY_NAME;
    }

    @Override
    public int inventorySize() {
        return Config.STATS_INVENTORY_SIZE;
    }

    @Override
    public List<StatsItemTemplate> itemTemplates() {
        ConfigurationSection section = Lazarus.getInstance().getConfig()
            .getSection("STATS_COMMAND.INVENTORY_ITEMS");
        List<StatsItemTemplate> templates = new ArrayList<>();

        section.getKeys(false).forEach(item -> templates.add(new StatsItemTemplate(
            section.getString(item + ".NAME"),
            section.getString(item + ".REPLACE"),
            section.getString(item + ".MATERIAL_ID"),
            section.getInt(item + ".SLOT") - 1)));

        return templates;
    }
}
