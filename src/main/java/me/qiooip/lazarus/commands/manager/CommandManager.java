package me.qiooip.lazarus.commands.manager;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.abilities.commands.AbilityCommand;
import me.qiooip.lazarus.abilities.commands.AbilityTimerCommand;
import me.qiooip.lazarus.commands.*;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.utils.ManagerEnabler;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.command.CommandMap;
import org.bukkit.command.defaults.BukkitCommand;

import java.util.ArrayList;
import java.util.List;

public class CommandManager implements ManagerEnabler {

    private final CommandMap commandMap;
    private final List<BaseCommand> commands;

    public CommandManager() {
        this.commandMap = NmsUtils.getInstance().getCommandMap();
        this.commands = new ArrayList<>();

        this.commands.add(new AbilityCommand());
        this.commands.add(new AbilityTimerCommand());


        this.commands.forEach(this::registerCommand);

        Lazarus.getInstance().log("- &7Enabled &a" + this.commands.size() + " &7commands.");
    }

    public void disable() {
        this.commands.clear();
    }

    void registerCommand(BukkitCommand command) {
        if(!Config.DISABLED_LAZARUS_COMMANDS.contains(command.getName())) {
            this.commandMap.register("lazarus", command);
        }
    }
}
