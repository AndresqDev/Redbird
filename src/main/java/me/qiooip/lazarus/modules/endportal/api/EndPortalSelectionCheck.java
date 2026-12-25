package me.qiooip.lazarus.modules.endportal.api;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public interface EndPortalSelectionCheck {

    boolean check(EndPortalSelection selection, Player player, Block block);
}
