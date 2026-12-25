package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakCommands;
import org.bukkit.Bukkit;

public final class LegacyKillstreakCommands implements KillstreakCommands {

    @Override
    public void dispatchConsole(String command) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }
}
