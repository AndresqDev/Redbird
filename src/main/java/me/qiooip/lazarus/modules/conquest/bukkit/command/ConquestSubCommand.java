package me.qiooip.lazarus.modules.conquest.bukkit.command;

import org.bukkit.command.CommandSender;

import java.util.List;

abstract class ConquestSubCommand {

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;

    protected ConquestSubCommand(String name, List<String> aliases, String permission, boolean forPlayersOnly) {
        this.name = name;
        this.aliases = aliases;
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
    }

    String getName() {
        return this.name;
    }

    List<String> getAliases() {
        return this.aliases;
    }

    String getPermission() {
        return this.permission;
    }

    boolean isForPlayersOnly() {
        return this.forPlayersOnly;
    }

    abstract void execute(CommandSender sender, String[] args);
}
