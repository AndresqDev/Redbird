package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimFactions;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimRole;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public final class LegacySubclaimFactions implements SubclaimFactions {

    @Override
    public boolean hasFaction(Player player) {
        return FactionsManager.getInstance().getPlayerFaction(player) != null;
    }

    @Override
    public boolean isSameFactionAt(Player player, Block block) {
        PlayerFaction playerFaction = FactionsManager.getInstance().getPlayerFaction(player);
        Faction factionAt = ClaimManager.getInstance().getFactionAt(block);
        return playerFaction != null && playerFaction == factionAt;
    }

    @Override
    public boolean isSameNonRaidableFactionAt(Player player, Block block) {
        PlayerFaction playerFaction = FactionsManager.getInstance().getPlayerFaction(player);
        Faction factionAt = ClaimManager.getInstance().getFactionAt(block);
        return playerFaction == factionAt && !((PlayerFaction) factionAt).isRaidable();
    }

    @Override
    public SubclaimRole role(Player player) {
        PlayerFaction playerFaction = FactionsManager.getInstance().getPlayerFaction(player);
        FactionPlayer fplayer = playerFaction.getMember(player);
        Role role = fplayer.getRole();

        switch(role) {
            case LEADER:
                return SubclaimRole.LEADER;
            case CO_LEADER:
                return SubclaimRole.CO_LEADER;
            case CAPTAIN:
                return SubclaimRole.CAPTAIN;
            default:
                return SubclaimRole.MEMBER;
        }
    }

    @Override
    public void sendFactionMessage(Player player, String message) {
        FactionsManager.getInstance().getPlayerFaction(player).sendMessage(message);
    }
}
