package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacyTopCommandsFactions implements TopCommandsFactions {

    @Override
    public TopCommandsFaction playerFaction(Player player) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(player);
        return faction == null ? null : new LegacyTopCommandsFaction(faction);
    }

    @Override
    public boolean sameFaction(Player first, Player second) {
        return FactionsManager.getInstance().getPlayerFaction(first)
            == FactionsManager.getInstance().getPlayerFaction(second);
    }

    @Override
    public String roleName(TopCommandsRole role) {
        return legacyRole(role).getName();
    }

    private static Role legacyRole(TopCommandsRole role) {
        switch(role) {
            case MEMBER: return Role.MEMBER;
            case CAPTAIN: return Role.CAPTAIN;
            case CO_LEADER: return Role.CO_LEADER;
            case LEADER: return Role.LEADER;
            default: throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    private static final class LegacyTopCommandsFaction implements TopCommandsFaction {

        private final PlayerFaction faction;

        private LegacyTopCommandsFaction(PlayerFaction faction) {
            this.faction = faction;
        }

        @Override
        public boolean isMember(Player player) {
            return this.faction.getMember(player) != null;
        }

        @Override
        public boolean hasRoleAtLeast(Player player, TopCommandsRole role) {
            FactionPlayer member = this.faction.getMember(player);
            return member.getRole().isAtLeast(legacyRole(role));
        }

        @Override
        public UUID focusedPlayer() {
            return this.faction.getFocusedPlayer();
        }

        @Override
        public void focusPlayer(Player target) {
            this.faction.focusPlayer(target);
        }

        @Override
        public void unfocusPlayer(OfflinePlayer target) {
            this.faction.unfocusPlayer(target);
        }

        @Override
        public void sendMessage(String message) {
            this.faction.sendMessage(message);
        }
    }
}
