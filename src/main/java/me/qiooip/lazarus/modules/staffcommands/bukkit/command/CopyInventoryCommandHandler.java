package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class CopyInventoryCommandHandler extends StaffCommand {

    private final StaffServer server;

    public CopyInventoryCommandHandler(StaffMessages messages, StaffServer server) {
        super(messages, "lazarus.copyinv", true);
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.messages.prefix() + this.messages.copyInventoryUsage());
            return;
        }

        Player target = this.server.getPlayer(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        Player player = (Player) sender;

        player.getInventory().setContents(target.getInventory().getContents());
        player.getInventory().setArmorContents(target.getInventory().getArmorContents());

        sender.sendMessage(this.messages.prefix() + this.messages.copyInventoryCopied()
            .replace("<player>", target.getName()));
    }
}
