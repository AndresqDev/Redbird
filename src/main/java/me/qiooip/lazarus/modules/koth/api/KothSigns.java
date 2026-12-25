package me.qiooip.lazarus.modules.koth.api;

import me.qiooip.lazarus.games.koth.KothData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface KothSigns {

    ItemStack createCapSign(Player capper, KothData koth);

    ItemStack createSignItem(List<String> lines);
}
