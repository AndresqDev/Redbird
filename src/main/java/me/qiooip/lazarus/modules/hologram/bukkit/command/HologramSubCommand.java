package me.qiooip.lazarus.modules.hologram.bukkit.command;

import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.List;

abstract class HologramSubCommand {

    protected final HologramApi api;
    protected final HologramMessages messages;

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;
    protected String prefix;

    HologramSubCommand(
        HologramApi api,
        HologramMessages messages,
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

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    protected boolean checkNumber(CommandSender sender, String number) {
        if(!isInteger(number)) {
            sender.sendMessage(this.prefix + this.messages.message(HologramMessage.COMMANDS_INVALID_NUMBER));
            return false;
        }
        return true;
    }

    protected static String joinArgs(String[] args, int start) {
        if(args.length < start) return "";

        return String.join(" ", Arrays.copyOfRange(args, start - 1, args.length));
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
