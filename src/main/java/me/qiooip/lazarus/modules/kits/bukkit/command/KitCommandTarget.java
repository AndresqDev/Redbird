package me.qiooip.lazarus.modules.kits.bukkit.command;

import me.qiooip.lazarus.modules.kits.bukkit.KitData;
import me.qiooip.lazarus.modules.kits.domain.KitType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public interface KitCommandTarget {

    KitData getKit(String name);

    void createKit(String name, KitType kitType, int delay);

    void removeKit(KitData kit);

    void editKit(Player player, KitData kit);

    void listKits(CommandSender sender);

    void giveKit(Player player, KitData kit);

    void giveKitWithCommand(CommandSender sender, Player player, KitData kit);
}
