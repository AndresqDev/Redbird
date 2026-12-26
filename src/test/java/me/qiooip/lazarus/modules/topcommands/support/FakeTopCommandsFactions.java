package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeTopCommandsFactions implements TopCommandsFactions {

    public final Map<UUID, FakeFaction> playerFactions = new HashMap<>();
    public final Map<TopCommandsRole, String> roleNames = new HashMap<>();
    public final List<OfflinePlayer> unfocusedTargets = new ArrayList<>();
    public final List<Player> focusedTargets = new ArrayList<>();
    public int playerFactionCalls;
    public int sameFactionCalls;
    public int roleNameCalls;

    public FakeTopCommandsFactions() {
        this.roleNames.put(TopCommandsRole.MEMBER, "Member");
        this.roleNames.put(TopCommandsRole.CAPTAIN, "Captain");
        this.roleNames.put(TopCommandsRole.CO_LEADER, "CoLeader");
        this.roleNames.put(TopCommandsRole.LEADER, "Leader");
    }

    public FakeFaction faction() {
        return new FakeFaction();
    }

    public FakeTopCommandsFactions assign(Player player, FakeFaction faction) {
        this.playerFactions.put(player.getUniqueId(), faction);
        return this;
    }

    @Override
    public TopCommandsFaction playerFaction(Player player) {
        this.playerFactionCalls++;
        return this.playerFactions.get(player.getUniqueId());
    }

    @Override
    public boolean sameFaction(Player first, Player second) {
        this.sameFactionCalls++;
        return this.playerFactions.get(first.getUniqueId())
            == this.playerFactions.get(second.getUniqueId());
    }

    @Override
    public String roleName(TopCommandsRole role) {
        this.roleNameCalls++;
        return this.roleNames.get(role);
    }

    public static final class FakeFaction implements TopCommandsFaction {

        public final Map<UUID, TopCommandsRole> members = new HashMap<>();
        public final List<String> messages = new ArrayList<>();
        public UUID focusedPlayer;
        public OfflinePlayer unfocusedTarget;
        public int focusedPlayerCalls;
        public int focusCalls;
        public int unfocusCalls;
        public int memberChecks;
        public int roleChecks;

        public FakeFaction member(Player player, TopCommandsRole role) {
            this.members.put(player.getUniqueId(), role);
            return this;
        }

        public FakeFaction focusedPlayer(UUID focusedPlayer) {
            this.focusedPlayer = focusedPlayer;
            return this;
        }

        @Override
        public boolean isMember(Player player) {
            this.memberChecks++;
            return this.members.containsKey(player.getUniqueId());
        }

        @Override
        public boolean hasRoleAtLeast(Player player, TopCommandsRole role) {
            this.roleChecks++;
            TopCommandsRole current = this.members.get(player.getUniqueId());
            return current.ordinal() >= role.ordinal();
        }

        @Override
        public UUID focusedPlayer() {
            this.focusedPlayerCalls++;
            return this.focusedPlayer;
        }

        @Override
        public void focusPlayer(Player target) {
            this.focusCalls++;
            this.focusedPlayer = target.getUniqueId();
        }

        @Override
        public void unfocusPlayer(OfflinePlayer target) {
            this.unfocusCalls++;
            this.unfocusedTarget = target;
            this.focusedPlayer = null;
        }

        @Override
        public void sendMessage(String message) {
            this.messages.add(message);
        }
    }
}
