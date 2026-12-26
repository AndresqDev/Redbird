package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.classes.Miner;
import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.classes.manager.PvpClassManager;
import me.qiooip.lazarus.classes.manager.PvpClassType;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMinerEffects;
import org.bukkit.command.CommandSender;

public final class LegacyTopCommandsMinerEffects implements TopCommandsMinerEffects {

    @Override
    public EffectInfo effectInfo() {
        PvpClassManager manager = Lazarus.getInstance().getPvpClassManager();
        PvpClass pvpClass = manager.getPvpClassByName(PvpClassType.MINER.getName());

        if(!(pvpClass instanceof Miner)) {
            return null;
        }

        Miner miner = (Miner) pvpClass;
        return new EffectInfo() {
            @Override
            public void sendEffectInfo(CommandSender sender) {
                miner.sendEffectInfo(sender);
            }
        };
    }
}
