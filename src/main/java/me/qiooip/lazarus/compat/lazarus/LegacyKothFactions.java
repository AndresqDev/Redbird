package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothFactionRef;
import me.qiooip.lazarus.modules.koth.api.KothFactions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public final class LegacyKothFactions implements KothFactions {

    @Override
    public KothFactionRef createKothFaction(String name, CommandSender sender) {
        SystemFaction faction = FactionsManager.getInstance().createSystemFaction(name, SystemType.KOTH, sender);
        return new KothFactionRef(faction.getId(), faction.getColor());
    }

    @Override
    public void disbandFaction(UUID factionId, CommandSender sender) {
        FactionsManager.getInstance().disbandFaction(factionId, sender);
    }

    @Override
    public void removeFactionsWithoutKoths(List<KothData> koths) {
        FactionsManager.getInstance().removeKothFactionsWithoutKoths(koths);
    }

    @Override
    public void rewardCapper(Player capper, int factionPoints) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(capper);

        if(faction != null) {
            faction.incrementPoints(factionPoints);
            faction.incrementKothsCapped();
        }
    }
}
