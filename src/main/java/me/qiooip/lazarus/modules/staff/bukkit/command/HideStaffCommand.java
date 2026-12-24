package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class HideStaffCommand extends StaffCommand {

    private final VanishApi manager;

    public HideStaffCommand(StaffMessages messages, VanishApi manager) {
        super(messages, "lazarus.hidestaff", true);
        this.manager = manager;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        this.manager.toggleHideStaff((Player) sender);
    }
}
