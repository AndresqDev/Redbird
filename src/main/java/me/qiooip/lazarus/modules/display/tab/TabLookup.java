package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.tab.PlayerTab;
import org.bukkit.entity.Player;

public interface TabLookup {

    PlayerTab getTab(Player player);
}
