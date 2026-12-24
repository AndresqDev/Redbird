package me.qiooip.lazarus.modules.loot.support;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class LootTestSupport {

    private LootTestSupport() {
    }

    public static FakeLootMessages messages() {
        FakeLootMessages messages = new FakeLootMessages();
        messages.prefix = "P";
        messages.playerUsage = new ArrayList<>(Arrays.asList("p1", "p2"));
        messages.adminUsage = new ArrayList<>(Arrays.asList("a1", "a2", "a3"));
        messages.put(LootMessage.COMMAND_HEADER, "HEADER");
        messages.put(LootMessage.COMMAND_FOOTER, "FOOTER");
        messages.put(LootMessage.LIST_TITLE, "TITLE");
        messages.put(LootMessage.LIST_FORMAT, "<loot>|<itemcount>|<amount>");
        messages.put(LootMessage.DOESNT_EXIST, "MISSING <loot>");
        messages.put(LootMessage.CLEAR_USAGE, "CLEAR_USAGE");
        messages.put(LootMessage.CLEAR_CLEARED, "CLEARED <loot>");
        messages.put(LootMessage.EDIT_USAGE, "EDIT_USAGE");
        messages.put(LootMessage.EDIT_EDITED, "EDITED <loot>");
        messages.put(LootMessage.SET_AMOUNT_USAGE, "SETAMOUNT_USAGE");
        messages.put(LootMessage.SET_AMOUNT_CHANGED, "CHANGED <loot> <amount>");
        messages.put(LootMessage.VIEW_USAGE, "VIEW_USAGE");
        messages.put(LootMessage.COMMANDS_COMMAND_NOT_FOUND, "NOTFOUND <command>");
        messages.put(LootMessage.COMMANDS_NO_PERMISSION, "NOPERM");
        messages.put(LootMessage.COMMANDS_FOR_PLAYERS_ONLY, "PLAYERS");
        messages.put(LootMessage.COMMANDS_INVALID_NUMBER, "INVALIDNUM");
        return messages;
    }

    public static LootData loot(String name, int amount, Inventory inventory, ItemStack... items) {
        LootData loot = new LootData();
        loot.setName(name);
        loot.setAmount(amount);
        loot.setInventory(inventory);
        loot.setItems(items);
        return loot;
    }

    public static InventoryView view(Inventory inventory, HumanEntity player) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getPlayer()).thenReturn(player);
        return view;
    }

    public static InventoryClickEvent clickEvent(InventoryView view) {
        return new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER, 0, false, false);
    }

    public static InventoryCloseEvent closeEvent(InventoryView view) {
        return new InventoryCloseEvent(view);
    }
}
