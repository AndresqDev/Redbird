package me.qiooip.lazarus.modules.conquest.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface ConquestSigns {

    ItemStack createCapSign(Player capper, String factionName);

    ItemStack createSignItem(List<String> lines);
}
