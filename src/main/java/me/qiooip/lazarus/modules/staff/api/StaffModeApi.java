package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.UUID;

public interface StaffModeApi extends StaffModeQuery {

    void toggleStaffMode(Player player);

    boolean isInStaffMode(Player player);

    boolean isInStaffModeOrVanished(UUID uuid);

    boolean isInStaffModeOrVanished(Player player);

    void inventoryInspect(Player player, Player target);

    void randomTeleport(Player player);

    Inventory previewInventory(Player target);
}
