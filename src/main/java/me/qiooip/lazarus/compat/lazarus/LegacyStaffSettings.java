package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.api.StaffSettings;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class LegacyStaffSettings implements StaffSettings {

    @Override
    public boolean staffModeOnJoinEnabled() {
        return Config.STAFF_MODE_ON_JOIN_ENABLED;
    }

    @Override
    public boolean vanishOnJoinEnabled() {
        return Config.VANISH_ON_JOIN_ENABLED;
    }

    @Override
    public boolean listShowVanishedStaff() {
        return Config.LIST_SHOW_VANISHED_STAFF;
    }

    @Override
    public String listNoStaffOnline() {
        return Config.LIST_NO_STAFF_ONLINE;
    }

    @Override
    public List<StaffItemConfig> staffItems() {
        ConfigurationSection section = Lazarus.getInstance().getConfig().getSection("STAFF_MODE_ITEMS");
        List<StaffItemConfig> items = new ArrayList<>();

        section.getKeys(false).forEach(item -> {
            ItemStack itemStack = ItemUtils.parseItem(section.getString(item + ".MATERIAL_ID"));
            if(itemStack == null) return;

            int slot = section.getInt(item + ".SLOT") - 1;
            String command = section.getString(item + ".COMMAND");
            String usage = section.getString(item + ".USAGE");
            String replacement = section.getString(item + ".REPLACEMENT_ITEM");

            ItemStack built = new ItemBuilder(itemStack)
                .setName(section.getString(Color.translate(item + ".NAME")))
                .setLore(Lazarus.getInstance().getConfig().getStringList("STAFF_MODE_ITEMS." + item + ".LORE"))
                .build();

            items.add(new StaffItemConfig(slot, command, usage, replacement, built));
        });

        return items;
    }
}
