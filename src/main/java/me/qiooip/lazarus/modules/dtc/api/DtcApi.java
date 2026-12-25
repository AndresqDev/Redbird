package me.qiooip.lazarus.modules.dtc.api;

import me.qiooip.lazarus.games.dtc.DtcData;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface DtcApi {

    DtcData getDtcData();

    boolean isActive();

    int getBreaksLeft();

    void startDtc(CommandSender sender, int breaks);

    void stopDtc(Player winner);
}
