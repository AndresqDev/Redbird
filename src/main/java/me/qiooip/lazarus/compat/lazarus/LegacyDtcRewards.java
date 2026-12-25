package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.dtc.api.DtcRewards;
import org.bukkit.entity.Player;

public final class LegacyDtcRewards implements DtcRewards {

    @Override
    public void rewardDtcDestroy(Player winner) {
        Lazarus.getInstance().getLootManager().getLootByName("DTC").handleRewards(winner);

        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(winner);

        if(faction != null) {
            faction.incrementPoints(Config.FACTION_TOP_DTC_DESTROY);
        }
    }
}
