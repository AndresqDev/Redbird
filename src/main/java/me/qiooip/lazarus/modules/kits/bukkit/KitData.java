package me.qiooip.lazarus.modules.kits.bukkit;

import me.qiooip.lazarus.modules.kits.domain.KitType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class KitData {

    private String name;
    private String permission;
    private int delay;
    private KitType type;
    private ItemStack[] contents;
    private ItemStack[] armor;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPermission() {
        return this.permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public int getDelay() {
        return this.delay;
    }

    public void setDelay(int delay) {
        this.delay = delay;
    }

    public KitType getType() {
        return this.type;
    }

    public void setType(KitType type) {
        this.type = type;
    }

    public ItemStack[] getContents() {
        return this.contents;
    }

    public void setContents(ItemStack[] contents) {
        this.contents = contents;
    }

    public ItemStack[] getArmor() {
        return this.armor;
    }

    public void setArmor(ItemStack[] armor) {
        this.armor = armor;
    }

    public void applyKit(Player target) {
        if (this.type == KitType.NORMAL) {
            this.applyNormalKit(target);
        } else {
            this.applyKitmapKit(target);
        }
    }

    public boolean shouldCancelEvent(int slot) {
        return slot >= 36 && (slot != 45 && slot != 46 && slot != 47 && slot != 48);
    }

    private void applyKitmapKit(Player target) {
        target.getInventory().setContents(this.contents);
        target.getInventory().setArmorContents(this.armor);
    }

    private void applyNormalKit(Player target) {
        for (ItemStack item : this.contents) {
            if (item == null) continue;
            this.addToInventoryOrDropToFloor(target, item);
        }

        PlayerInventory inventory = target.getInventory();

        for (int i = 0; i < 4; i++) {
            int index = inventory.getSize() + i;

            ItemStack armorPart = this.armor[i];
            if (armorPart == null) continue;

            if (inventory.getItem(inventory.getSize() + i) != null) {
                this.addToInventoryOrDropToFloor(target, armorPart);
            } else {
                inventory.setItem(index, armorPart);
            }
        }
    }

    private void addToInventoryOrDropToFloor(Player player, ItemStack itemStack) {
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), itemStack);
        } else {
            player.getInventory().addItem(itemStack);
        }
    }
}
