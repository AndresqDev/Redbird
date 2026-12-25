package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.kitmap.api.KitmapCommands;
import org.bukkit.Bukkit;

public final class LegacyKitmapCommands implements KitmapCommands {

    @Override
    public void dispatchConsole(String command) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }
}
