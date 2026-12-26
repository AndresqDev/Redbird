package me.qiooip.lazarus.modules.subclaim.support;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimFactions;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimRole;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeSubclaimFactions implements SubclaimFactions {

    public boolean hasFaction = true;
    public boolean sameFaction = true;
    public boolean sameNonRaidable = true;
    public final Map<Player, SubclaimRole> roles = new HashMap<>();
    public final List<String> factionMessages = new ArrayList<>();
    public int hasFactionCalls;
    public int sameFactionCalls;
    public int nonRaidableCalls;

    @Override
    public boolean hasFaction(Player player) {
        this.hasFactionCalls++;
        return this.hasFaction;
    }

    @Override
    public boolean isSameFactionAt(Player player, Block block) {
        this.sameFactionCalls++;
        return this.sameFaction;
    }

    @Override
    public boolean isSameNonRaidableFactionAt(Player player, Block block) {
        this.nonRaidableCalls++;
        return this.sameNonRaidable;
    }

    @Override
    public SubclaimRole role(Player player) {
        return this.roles.getOrDefault(player, SubclaimRole.MEMBER);
    }

    @Override
    public void sendFactionMessage(Player player, String message) {
        this.factionMessages.add(message);
    }
}
