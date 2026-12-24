package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class RandomTeleportCommand extends StaffCommand {

    private final StaffModeApi manager;

    public RandomTeleportCommand(StaffMessages messages, StaffModeApi manager) {
        super(messages, "lazarus.randomteleport", true);
        this.manager = manager;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        this.manager.randomTeleport((Player) sender);
    }
}
