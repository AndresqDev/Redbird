package me.qiooip.lazarus.modules.koth.bukkit.command;

import org.bukkit.command.CommandSender;

import java.util.List;

abstract class KothSubCommand {

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;
    private final boolean executeAsync;

    protected KothSubCommand(String name, List<String> aliases, String permission,
                             boolean forPlayersOnly, boolean executeAsync) {
        this.name = name;
        this.aliases = aliases;
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
        this.executeAsync = executeAsync;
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

    boolean isExecuteAsync() {
        return this.executeAsync;
    }

    abstract void execute(CommandSender sender, String[] args);
}
