package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class StaffItemConfig {

    private final int slot;
    private final String command;
    private final String usage;
    private final String replacementItem;
    private final ItemStack item;

    public StaffItemConfig(int slot, String command, String usage, String replacementItem, ItemStack item) {
        this.slot = slot;
        this.command = command;
        this.usage = usage;
        this.replacementItem = replacementItem;
        this.item = Objects.requireNonNull(item, "item");
    }

    public int getSlot() {
        return this.slot;
    }

    public String getCommand() {
        return this.command;
    }

    public String getUsage() {
        return this.usage;
    }

    public String getReplacementItem() {
        return this.replacementItem;
    }

    public ItemStack getItem() {
        return this.item;
    }
}
