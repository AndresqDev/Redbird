package me.qiooip.lazarus.modules.subclaim.api;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public interface SubclaimFactions {

    boolean hasFaction(Player player);

    boolean isSameFactionAt(Player player, Block block);

    boolean isSameNonRaidableFactionAt(Player player, Block block);

    SubclaimRole role(Player player);

    void sendFactionMessage(Player player, String message);
}
