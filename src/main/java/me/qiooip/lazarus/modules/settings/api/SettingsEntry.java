package me.qiooip.lazarus.modules.settings.api;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class SettingsEntry {

    private final ItemStack item;
    private final int slot;
    private final String type;
    private final String command;
    private final List<String> toggledOnLore;
    private final List<String> toggledOffLore;

    public SettingsEntry(
        ItemStack item,
        int slot,
        String type,
        String command,
        List<String> toggledOnLore,
        List<String> toggledOffLore
    ) {
        this.item = item;
        this.slot = slot;
        this.type = type;
        this.command = command;
        this.toggledOnLore = toggledOnLore;
        this.toggledOffLore = toggledOffLore;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public int getSlot() {
        return this.slot;
    }

    public String getType() {
        return this.type;
    }

    public String getCommand() {
        return this.command;
    }

    public List<String> getToggledOnLore() {
        return this.toggledOnLore;
    }

    public List<String> getToggledOffLore() {
        return this.toggledOffLore;
    }
}
