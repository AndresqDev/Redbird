package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import org.bukkit.command.CommandSender;

import java.util.List;

abstract class DtcSubCommand {

    protected final DtcApi api;
    protected final DtcMessages messages;

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;

    DtcSubCommand(
        DtcApi api,
        DtcMessages messages,
        String name,
        List<String> aliases,
        String permission,
        boolean forPlayersOnly
    ) {
        this.api = api;
        this.messages = messages;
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
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.COMMANDS_INVALID_NUMBER));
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
