package me.qiooip.lazarus.modules.bottle.support;

import me.qiooip.lazarus.modules.bottle.api.BottleItems;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public final class FakeBottleItems implements BottleItems {

    public final List<CreateCall> created = new ArrayList<>();
    public final List<Player> removed = new ArrayList<>();
    public final List<AddCall> added = new ArrayList<>();
    public ItemStack nextBottle;

    @Override
    public ItemStack createBottle(String name, List<String> lore) {
        this.created.add(new CreateCall(name, new ArrayList<>(lore)));
        if(this.nextBottle != null) {
            return this.nextBottle;
        }
        return mock(ItemStack.class);
    }

    @Override
    public void removeOneItem(Player player) {
        this.removed.add(player);
    }

    @Override
    public void addToInventoryOrDrop(Player player, ItemStack item) {
        this.added.add(new AddCall(player, item));
    }

    public static final class CreateCall {

        public final String name;
        public final List<String> lore;

        private CreateCall(String name, List<String> lore) {
            this.name = name;
            this.lore = lore;
        }
    }

    public static final class AddCall {

        public final Player player;
        public final ItemStack item;

        private AddCall(Player player, ItemStack item) {
            this.player = player;
            this.item = item;
        }
    }
}
