package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class LootClearCommand extends LootSubCommand {

    LootClearCommand(LootService service, LootMessages messages) {
        super(service, messages, "clear", Collections.emptyList(), "lazarus.loot.clear", false, false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.CLEAR_USAGE));
            return;
        }

        LootData loot = this.service.getLootByName(args[0]);

        if(loot == null) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.DOESNT_EXIST).replace("<loot>", args[0]));
            return;
        }

        this.service.clearLoot(loot);

        sender.sendMessage(this.prefix + this.messages.message(LootMessage.CLEAR_CLEARED).replace("<loot>", loot.getName()));
    }
}
