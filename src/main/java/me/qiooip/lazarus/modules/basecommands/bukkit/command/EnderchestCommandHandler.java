package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class EnderchestCommandHandler extends BaseCommandHandler {

    public EnderchestCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.enderchest", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(this.context().settings().combatTagDisableEnderchests()
            && this.context().timers().isCombatTagged(player)) {
            player.sendMessage(this.message(BaseCommandMessage.COMBAT_TAG_ENDERCHEST_DENY));
            return;
        }

        if(args.length == 0) {
            player.openInventory(player.getEnderChest());
            return;
        }

        if(!this.checkPermission(sender, "lazarus.enderchest.others")) return;

        Player target = this.context().server().player(args[0]);
        if(!this.checkPlayer(sender, target, args[0])) return;

        player.openInventory(target.getEnderChest());
    }
}
