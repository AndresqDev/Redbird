package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class StaffModeCommand extends StaffCommand {

    private final StaffModeApi manager;
    private final StaffPlayers players;
    private final StaffBroadcasts broadcasts;

    public StaffModeCommand(StaffMessages messages, StaffModeApi manager, StaffPlayers players,
                            StaffBroadcasts broadcasts) {
        super(messages, "lazarus.staffmode", false);
        this.manager = manager;
        this.players = players;
        this.broadcasts = broadcasts;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;

            this.manager.toggleStaffMode((Player) sender);
            return;
        }

        if(!this.checkPermission(sender, "lazarus.staffmode.others")) return;

        Player target = this.players.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        this.manager.toggleStaffMode(target);

        this.sendChangedMessage(sender, target, this.manager.isInStaffMode(target)
            ? this.messages.message(StaffMessage.STAFF_MODE_ENABLED_OTHERS)
            : this.messages.message(StaffMessage.STAFF_MODE_DISABLED_OTHERS));
    }

    private void sendChangedMessage(CommandSender sender, Player target, String message) {
        this.broadcasts.sendToPermitted(this.messages.prefix() + message
            .replace("<player>", sender.getName())
            .replace("<target>", target.getName()), "lazarus.staff");
    }
}
