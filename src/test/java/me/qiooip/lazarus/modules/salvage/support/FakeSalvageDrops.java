package me.qiooip.lazarus.modules.salvage.support;

import me.qiooip.lazarus.modules.salvage.api.SalvageDrops;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeSalvageDrops implements SalvageDrops {

    public final List<Player> players = new ArrayList<>();
    public final List<ItemStack> items = new ArrayList<>();

    @Override
    public void addToInventoryOrDrop(Player player, ItemStack item) {
        this.players.add(player);
        this.items.add(item);
    }
}
