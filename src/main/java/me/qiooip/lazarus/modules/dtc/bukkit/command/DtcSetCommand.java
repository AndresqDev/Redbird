package me.qiooip.lazarus.modules.dtc.bukkit.command;

import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashSet;

final class DtcSetCommand extends DtcSubCommand {

    private final DtcLocationFormatter locationFormatter;

    DtcSetCommand(DtcApi api, DtcMessages messages, DtcLocationFormatter locationFormatter) {
        super(api, messages, "set", Collections.emptyList(), "lazarus.dtc.set", true);
        this.locationFormatter = locationFormatter;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        Block targetBlock = player.getTargetBlock((HashSet<Byte>) null, 5);

        if(targetBlock == null || targetBlock.getType() != Material.OBSIDIAN) {
            player.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.SET_MUST_BE_OBSIDIAN));
            return;
        }

        this.api.getDtcData().setLocation(targetBlock.getLocation());
        if(!this.api.isActive()) targetBlock.setType(Material.AIR);

        player.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.SET_CORE_SET)
            .replace("<location>", this.locationFormatter.formatLocation(targetBlock.getLocation())));
    }
}
