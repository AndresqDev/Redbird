package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.function.Supplier;

final class ConquestLootCommand extends ConquestSubCommand {

    private final Supplier<LootApi> lootApi;

    ConquestLootCommand(Supplier<LootApi> lootApi) {
        super("loot", Collections.emptyList(), null, true);
        this.lootApi = lootApi;
    }

    @Override
    void execute(CommandSender sender, String[] args) {
        LootData loot = this.lootApi.get().getLootByName("Conquest");
        ((Player) sender).openInventory(loot.getInventory());
    }
}
