package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleText;
import org.bukkit.command.CommandSender;

import java.util.List;

abstract class ScheduleSubCommand {

    protected final ScheduleService service;
    protected final ScheduleMessages messages;

    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;
    private final boolean executeAsync;
    private String prefix;

    ScheduleSubCommand(
        ScheduleService service,
        ScheduleMessages messages,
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
        if(!ScheduleText.isInteger(number)) {
            sender.sendMessage(this.prefix + this.messages.message(ScheduleMessage.COMMANDS_INVALID_NUMBER));
            return false;
        }
        return true;
    }

    public abstract void execute(CommandSender sender, String[] args);
}
