package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.recipes.api.RecipesUpdater;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.entity.Player;

public final class LegacyRecipesUpdater implements RecipesUpdater {

    @Override
    public void updateInventory(Player player) {
        ItemUtils.updateInventory(player);
    }
}
