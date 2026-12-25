package me.qiooip.lazarus.modules.autosmelt.api;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

public interface AutoSmeltApi {

    boolean handleAutoSmelt(Player player, Block block, Cancellable event);
}
