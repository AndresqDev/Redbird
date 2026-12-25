package me.qiooip.lazarus.modules.dragon.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.function.Supplier;

final class DragonLootCommand extends DragonSubCommand {

    private final Supplier<LootApi> lootApi;

    DragonLootCommand(Supplier<LootApi> lootApi) {
        super("loot", Collections.emptyList(), null, true);
        this.lootApi = lootApi;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        LootData loot = this.lootApi.get().getLootByName("EnderDragon");
        ((Player) sender).openInventory(loot.getInventory());
    }
}
