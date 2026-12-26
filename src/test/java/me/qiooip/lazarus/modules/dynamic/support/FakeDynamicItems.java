package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicItems;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicItems implements DynamicItems {

    public EntityType spawnerType = EntityType.CREEPER;
    public final List<Player> removed = new ArrayList<>();
    public short lastDurability;
    public int spawnerTypeCalls;

    @Override
    public void removeOneItem(Player player) {
        this.removed.add(player);
    }

    @Override
    public EntityType spawnerTypeFromDurability(short durability) {
        this.lastDurability = durability;
        this.spawnerTypeCalls++;
        return this.spawnerType;
    }
}
