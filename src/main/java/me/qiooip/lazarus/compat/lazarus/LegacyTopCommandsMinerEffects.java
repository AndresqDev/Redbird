package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import org.bukkit.command.CommandSender;

public final class LegacyTopCommandsMinerEffects implements TopCommandsMinerEffects {

    @Override
    public EffectInfo effectInfo() {
        PvpApi pvpApi = Lazarus.getInstance().getPvpApi();
        return new EffectInfo() {
            @Override
            public void sendEffectInfo(CommandSender sender) {
                pvpApi.sendMinerEffectInfo(sender);
            }
        };
    }
}
