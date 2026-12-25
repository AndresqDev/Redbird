package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.conquest.api.ConquestSigns;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.apache.commons.lang.time.FastDateFormat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class LegacyConquestSigns implements ConquestSigns {

    @Override
    public ItemStack createCapSign(Player capper, String factionName) {
        FastDateFormat fastDateFormat = FastDateFormat.getInstance(Config.DATE_FORMAT, Config.TIMEZONE, Locale.ENGLISH);

        return new ItemBuilder(Material.SIGN, 1).setName(Config.CONQUEST_CAPPED_SIGN_NAME)
            .setLore(Config.CONQUEST_CAPPED_SIGN_LORE.stream().map(line -> line
                .replace("<faction>", factionName)
                .replace("<date>", fastDateFormat.format(System.currentTimeMillis()))).collect(Collectors.toList()))
            .build();
    }

    @Override
    public ItemStack createSignItem(List<String> lines) {
        return new ItemBuilder(Material.SIGN, 1).setName(Config.CONQUEST_CAPPED_SIGN_NAME)
            .setLore(lines).build();
    }
}
