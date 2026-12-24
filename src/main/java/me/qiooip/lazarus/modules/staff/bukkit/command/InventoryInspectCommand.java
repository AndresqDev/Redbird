package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class InventoryInspectCommand extends StaffCommand {

    private final StaffModeApi manager;
    private final StaffPlayers players;

    public InventoryInspectCommand(StaffMessages messages, StaffModeApi manager, StaffPlayers players) {
        super(messages, "lazarus.invinspect", true);
        this.manager = manager;
        this.players = players;
    }

    @Override
    protected void run(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(StaffMessage.INVENTORY_INSPECT_USAGE));
            return;
        }

        Player player = (Player) sender;
        Player target = this.players.getPlayer(args[0]);

        if(this.checkPlayer(player, target, args[0])) {
            this.manager.inventoryInspect(player, target);
        }
    }
}
