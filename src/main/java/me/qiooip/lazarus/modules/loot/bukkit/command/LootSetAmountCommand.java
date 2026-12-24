package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class LootSetAmountCommand extends LootSubCommand {

    LootSetAmountCommand(LootService service, LootMessages messages) {
        super(service, messages, "setamount", Collections.emptyList(), "lazarus.loot.setamount", false, false);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.SET_AMOUNT_USAGE));
            return;
        }

        LootData loot = this.service.getLootByName(args[0]);

        if(loot == null) {
            sender.sendMessage(this.prefix + this.messages.message(LootMessage.DOESNT_EXIST).replace("<loot>", args[0]));
            return;
        }

        if(!this.checkNumber(sender, args[1])) return;

        loot.setAmount(Math.abs(Integer.parseInt(args[1])));

        sender.sendMessage(this.prefix + this.messages.message(LootMessage.SET_AMOUNT_CHANGED)
            .replace("<loot>", loot.getName()).replace("<amount>", args[1]));
    }
}
