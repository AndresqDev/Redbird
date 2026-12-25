package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcLoot;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

final class DtcLootCommand extends DtcSubCommand {

    private final DtcLoot loot;

    DtcLootCommand(DtcApi api, DtcMessages messages, DtcLoot loot) {
        super(api, messages, "loot", Collections.emptyList(), null, true);
        this.loot = loot;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        this.loot.openLoot((Player) sender);
    }
}
