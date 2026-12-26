package me.qiooip.lazarus.modules.display.api;

import org.bukkit.entity.Player;

import java.util.List;

public interface DisplayLunar {

    void overrideNametag(Player target, List<String> nametag, Player viewer);
}
