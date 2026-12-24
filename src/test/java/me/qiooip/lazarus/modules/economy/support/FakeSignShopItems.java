package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.bukkit.SignShopItems;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class FakeSignShopItems implements SignShopItems {

    private final Map<String, ItemStack> parsedItems = new HashMap<>();
    private final Map<ItemStack, String> itemNames = new IdentityHashMap<>();
    private final List<String> parseRequests = new ArrayList<>();
    private final List<WithAmountCall> withAmountCalls = new ArrayList<>();
    private final List<AmountCall> amountCalls = new ArrayList<>();
    private final List<Removal> removals = new ArrayList<>();

    private ItemStack crowbar;
    private int crowbarCalls;
    private ItemStack withAmountResult;
    private int amountResult;

    public void parsedItem(String value, ItemStack item) {
        this.parsedItems.put(value, item);
    }

    public void itemName(ItemStack item, String name) {
        this.itemNames.put(item, name);
    }

    public void crowbar(ItemStack crowbar) {
        this.crowbar = crowbar;
    }

    public void withAmountResult(ItemStack withAmountResult) {
        this.withAmountResult = withAmountResult;
    }

    public void amountResult(int amountResult) {
        this.amountResult = amountResult;
    }

    public List<String> parseRequests() {
        return this.parseRequests;
    }

    public int crowbarCalls() {
        return this.crowbarCalls;
    }

    public List<WithAmountCall> withAmountCalls() {
        return this.withAmountCalls;
    }

    public List<AmountCall> amountCalls() {
        return this.amountCalls;
    }

    public List<Removal> removals() {
        return this.removals;
    }

    @Override
    public ItemStack parseItem(String value) {
        this.parseRequests.add(value);
        return this.parsedItems.get(value);
    }

    @Override
    public String itemName(ItemStack item) {
        return this.itemNames.get(item);
    }

    @Override
    public ItemStack crowbar() {
        this.crowbarCalls++;
        return this.crowbar;
    }

    @Override
    public ItemStack withAmount(ItemStack item, int amount) {
        this.withAmountCalls.add(new WithAmountCall(item, amount));
        return this.withAmountResult != null ? this.withAmountResult : item;
    }

    @Override
    public int itemAmount(Player player, ItemStack item) {
        this.amountCalls.add(new AmountCall(player, item));
        return this.amountResult;
    }

    @Override
    public void removeItem(Inventory inventory, ItemStack item, int amount) {
        this.removals.add(new Removal(inventory, item, amount));
    }

    public static final class WithAmountCall {

        public final ItemStack item;
        public final int amount;

        private WithAmountCall(ItemStack item, int amount) {
            this.item = item;
            this.amount = amount;
        }
    }

    public static final class AmountCall {

        public final Player player;
        public final ItemStack item;

        private AmountCall(Player player, ItemStack item) {
            this.player = player;
            this.item = item;
        }
    }

    public static final class Removal {

        public final Inventory inventory;
        public final ItemStack item;
        public final int amount;

        private Removal(Inventory inventory, ItemStack item, int amount) {
            this.inventory = inventory;
            this.item = item;
            this.amount = amount;
        }
    }
}
