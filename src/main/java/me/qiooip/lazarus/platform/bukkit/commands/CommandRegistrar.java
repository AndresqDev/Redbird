package me.qiooip.lazarus.platform.bukkit.commands;

import java.util.List;

public interface CommandRegistrar {

    void register(String name, List<String> aliases, CommandHandler handler);
}
