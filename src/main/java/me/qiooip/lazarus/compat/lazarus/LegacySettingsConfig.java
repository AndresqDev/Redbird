package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.settings.api.SettingsConfig;
import me.qiooip.lazarus.modules.settings.api.SettingsEntry;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class LegacySettingsConfig implements SettingsConfig {

    @Override
    public String inventoryName() {
        return Config.PLAYER_SETTINGS_INVENTORY_NAME;
    }

    @Override
    public int inventorySize() {
        return Config.PLAYER_SETTINGS_INVENTORY_SIZE;
    }

    @Override
    public List<SettingsEntry> loadEntries() {
        ConfigurationSection section = Lazarus.getInstance().getConfig().getSection("PLAYER_SETTINGS.SETTINGS");
        List<SettingsEntry> entries = new ArrayList<>();

        section.getKeys(false).forEach(key -> {
            ItemStack itemStack = ItemUtils.parseItem(section.getString(key + ".MATERIAL_ID"));
            if(itemStack == null) return;

            ItemBuilder builder = new ItemBuilder(itemStack);
            builder = builder.setName(section.getString(Color.translate(key + ".NAME")));
            int slot = section.getInt(key + ".SLOT") - 1;
            String type = section.getString(key + ".SETTING");
            String command = section.getString(key + ".COMMAND");
            List<String> toggledOnLore = section.getStringList(key + ".TOGGLED_ON_LORE")
                .stream().map(Color::translate).collect(Collectors.toList());
            List<String> toggledOffLore = section.getStringList(key + ".TOGGLED_OFF_LORE")
                .stream().map(Color::translate).collect(Collectors.toList());

            entries.add(new SettingsEntry(builder.build(), slot, type, command, toggledOnLore, toggledOffLore));
        });

        return entries;
    }
}
