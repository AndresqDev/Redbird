package me.qiooip.lazarus.modules.mountain.bukkit.command;

import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;
import org.bukkit.command.CommandSender;

import java.util.List;

abstract class MountainSubCommand {

    protected final MountainApi api;
    protected final MountainMessages messages;
    protected final String prefix;

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;

    MountainSubCommand(
        MountainApi api,
        MountainMessages messages,
        String prefix,
        String name,
        List<String> aliases,
        String permission,
        boolean forPlayersOnly
    ) {
        this.api = api;
        this.messages = messages;
        this.prefix = prefix;
        this.name = name;
        this.aliases = aliases;
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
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

    protected boolean checkNumber(CommandSender sender, String number) {
        if(!isInteger(number)) {
            sender.sendMessage(this.prefix + this.messages.message(MountainMessage.COMMANDS_INVALID_NUMBER));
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
