package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class LootEditCommand extends LootSubCommand {

    LootEditCommand(LootService service, LootMessages messages) {
        super(service, messages, "edit", Collections.emptyList(), "lazarus.loot.edit", true, false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.EDIT_USAGE));
            return;
        }

        LootData loot = this.service.getLootByName(args[0]);

        if(loot == null) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.DOESNT_EXIST).replace("<loot>", args[0]));
            return;
        }

        this.service.editLoot((Player) sender, loot);
    }
}
