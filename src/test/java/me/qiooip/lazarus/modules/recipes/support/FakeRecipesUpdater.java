package me.qiooip.lazarus.modules.recipes.support;

import me.qiooip.lazarus.modules.recipes.api.RecipesUpdater;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeRecipesUpdater implements RecipesUpdater {

    public final List<Player> updated = new ArrayList<>();

    @Override
    public void updateInventory(Player player) {
        this.updated.add(player);
    }
}
