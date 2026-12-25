package me.qiooip.lazarus.modules.king.bukkit.command;

import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.api.KingMessages;
import org.bukkit.command.CommandSender;

import java.util.List;

abstract class KingSubCommand {

    protected final KingApi api;
    protected final KingMessages messages;
    protected final String prefix;

    private final String name;
    private final List<String> aliases;
    private final String permission;

    KingSubCommand(
        KingApi api,
        KingMessages messages,
        String prefix,
        String name,
        List<String> aliases,
        String permission
    ) {
        this.api = api;
        this.messages = messages;
        this.prefix = prefix;
        this.name = name;
        this.aliases = aliases;
        this.permission = permission;
    }

    public String getName() {
        return this.name;
    }

    public List<String> getAliases() {
        return this.aliases;
    }

    public String getPermission() {
        return this.permission;
    }

    public abstract void execute(CommandSender sender, String[] args);
}
