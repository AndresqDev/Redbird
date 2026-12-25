package me.qiooip.lazarus.modules.warps.api;

import org.bukkit.World;

public interface WarpFormatter {

    String capitalize(String value);

    String formatWorld(World world);
}
