package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.api.DragonFactory;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;

public final class LegacyDragonFactory implements DragonFactory {

    @Override
    public void register() {
        NmsUtils.getInstance().registerEnderDragon();
    }

    @Override
    public EnderDragon spawn(Location location, LootData loot, String name, int health) {
        return NmsUtils.getInstance().spawnEnderDragon(location, loot, name, health);
    }
}
