package me.qiooip.lazarus.modules.deathmessage.support;

import me.qiooip.lazarus.modules.deathmessage.api.DeathMessageItems;
import org.bukkit.inventory.ItemStack;

public final class FakeDeathMessageItems implements DeathMessageItems {

    public String itemName = "Sword";

    @Override
    public String itemName(ItemStack item) {
        return this.itemName;
    }

    @Override
    public String entityName(String typeName) {
        return "ENTITY:" + typeName;
    }
}
