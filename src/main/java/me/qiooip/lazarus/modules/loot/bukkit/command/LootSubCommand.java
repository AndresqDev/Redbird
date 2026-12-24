package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import org.bukkit.command.CommandSender;

import java.util.List;

abstract class LootSubCommand {

    protected final LootService service;
    protected final LootMessages messages;

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;
    private final boolean executeAsync;
    protected String prefix;

    LootSubCommand(
        LootService service,
        LootMessages messages,
        String name,
        List<String> aliases,
        String permission,
        boolean forPlayersOnly,
        boolean executeAsync
    ) {
        this.service = service;
        this.messages = messages;
        this.name = name;
        this.aliases = aliases;
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
        this.executeAsync = executeAsync;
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

    public boolean isForPlayersOnly() {
        return this.forPlayersOnly;
    }

    public boolean isExecuteAsync() {
        return this.executeAsync;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    protected boolean checkNumber(CommandSender sender, String number) {
        if(!isInteger(number)) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.COMMANDS_INVALID_NUMBER));
            return false;
        }
        return true;
    }

    private static boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException e) {
            return false;
        }
    }

    public abstract void execute(CommandSender sender, String[] args);
}
