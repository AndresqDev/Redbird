package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothSigns;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.apache.commons.lang.time.FastDateFormat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class LegacyKothSigns implements KothSigns {

    @Override
    public ItemStack createCapSign(Player capper, KothData koth) {
        FastDateFormat fastDateFormat = FastDateFormat.getInstance(Config.DATE_FORMAT, Config.TIMEZONE, Locale.ENGLISH);

        return new ItemBuilder(Material.SIGN, 1).setName(Config.KOTH_CAPPED_SIGN_NAME)
            .setLore(Config.KOTH_CAPPED_SIGN_LORE.stream().map(line -> line
                .replace("<koth>", koth.getName()).replace("<capper>", capper.getName())
                .replace("<date>", fastDateFormat.format(System.currentTimeMillis()))).collect(Collectors.toList()))
            .build();
    }

    @Override
    public ItemStack createSignItem(List<String> lines) {
        return new ItemBuilder(Material.SIGN, 1).setName(Config.KOTH_CAPPED_SIGN_NAME)
            .setLore(lines).build();
    }
}
