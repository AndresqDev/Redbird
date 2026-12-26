package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarFaction;
import me.qiooip.lazarus.modules.lunarclient.api.LunarFactions;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeLunarFactions implements LunarFactions {

    public final Map<UUID, LunarFaction> byPlayer = new HashMap<>();
    public final Map<UUID, FakeLunarFaction> byId = new HashMap<>();
    public final List<Player> lookups = new ArrayList<>();
    public boolean copyFactions;

    @Override
    public LunarFaction getPlayerFaction(Player player) {
        this.lookups.add(player);
        LunarFaction faction = this.byPlayer.get(player.getUniqueId());

        if(faction instanceof FakeLunarFaction) {
            FakeLunarFaction fake = (FakeLunarFaction) faction;
            return this.copyFactions ? this.byId.get(fake.getId()) : fake;
        }

        return faction;
    }

    public FakeLunarFaction create(UUID id) {
        FakeLunarFaction faction = new FakeLunarFaction(id);
        this.byId.put(id, faction);
        return faction;
    }

    public void assign(Player player, FakeLunarFaction faction) {
        this.byPlayer.put(player.getUniqueId(), faction);
    }
}
