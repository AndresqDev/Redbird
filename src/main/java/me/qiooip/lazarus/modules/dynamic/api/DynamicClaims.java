package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.Location;
import org.bukkit.block.Block;

public interface DynamicClaims {

    boolean isKothOrConquestAt(Block block);

    boolean isSafezone(Location location);
}
