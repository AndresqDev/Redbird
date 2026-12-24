package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class VanishCommand extends StaffCommand {

    private final VanishApi manager;
    private final StaffPlayers players;
    private final StaffBroadcasts broadcasts;

    public VanishCommand(StaffMessages messages, VanishApi manager, StaffPlayers players,
                         StaffBroadcasts broadcasts) {
        super(messages, "lazarus.vanish", false);
        this.manager = manager;
        this.players = players;
        this.broadcasts = broadcasts;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length == 0) {
            if(!this.checkConsoleSender(sender)) return;
            this.manager.toggleVanish((Player) sender);
            return;
        }

        if(args[0].equalsIgnoreCase("build")) {
            if(!this.checkConsoleSender(sender)) return;
            this.manager.toggleVanishBuild((Player) sender);
            return;
        }

        if(!this.checkPermission(sender, "lazarus.vanish.others")) return;

        Player target = this.players.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        this.manager.toggleVanish(target);

        this.sendChangedMessage(sender, target, this.manager.isVanished(target)
            ? this.messages.message(StaffMessage.VANISH_ENABLED_OTHERS)
            : this.messages.message(StaffMessage.VANISH_DISABLED_OTHERS));
    }

    private void sendChangedMessage(CommandSender sender, Player target, String message) {
        this.broadcasts.sendToPermitted(this.messages.prefix() + message
            .replace("<player>", sender.getName())
            .replace("<target>", target.getName()), "lazarus.staff");
    }
}
