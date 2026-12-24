package me.qiooip.lazarus.modules.loot.bukkit.command;

import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.bukkit.LootService;
import org.bukkit.command.CommandSender;

import java.util.Collections;

final class LootListCommand extends LootSubCommand {

    LootListCommand(LootService service, LootMessages messages) {
        super(service, messages, "list", Collections.emptyList(), null, false, true);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.service.listLoots(sender);
    }
}
