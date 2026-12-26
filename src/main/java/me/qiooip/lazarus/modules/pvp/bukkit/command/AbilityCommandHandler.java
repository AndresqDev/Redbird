package me.qiooip.lazarus.modules.pvp.bukkit.command;

import me.qiooip.lazarus.modules.pvp.abilities.AbilitiesService;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpMessages;
import me.qiooip.lazarus.modules.pvp.api.PvpPlayers;
import me.qiooip.lazarus.modules.pvp.domain.TextFormat;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class AbilityCommandHandler implements CommandHandler {

    private final AbilitiesService abilities;
    private final PvpMessages messages;
    private final PvpPlayers players;

    public AbilityCommandHandler(AbilitiesService abilities, PvpMessages messages, PvpPlayers players) {
        this.abilities = abilities;
        this.messages = messages;
        this.players = players;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if(!sender.hasPermission("lazarus.ability")) {
            sender.sendMessage(this.messages.text("PREFIX") + this.messages.text("COMMANDS.NO_PERMISSION"));
            return true;
        }

        if(args.length < 2) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_COMMAND.USAGE"));
            return true;
        }

        Player target = this.players.getPlayer(args[0]);
        if(target == null) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("COMMANDS.PLAYER_NOT_ONLINE").replace("<player>", args[0]));
            return true;
        }

        if(target.getInventory().firstEmpty() == -1) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_COMMAND.INVENTORY_FULL")
                    .replace("<player>", target.getName()));
            return true;
        }

        AbilityType type = AbilityType.getByName(args[1]);
        if(type == null) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_COMMAND.NOT_FOUND").replace("<name>", args[1]));
            return true;
        }

        AbilityItem ability = this.abilities.getEnabledAbilities().get(type);
        if(ability == null) {
            sender.sendMessage(this.messages.text("PREFIX")
                + this.messages.text("ABILITIES.ABILITY_COMMAND.NOT_ENABLED").replace("<name>", type.getName()));
            return true;
        }

        int amount = 1;
        if(args.length == 3) {
            if(!TextFormat.isInteger(args[2])) {
                sender.sendMessage(this.messages.text("PREFIX") + this.messages.text("COMMANDS.INVALID_NUMBER"));
                return true;
            }

            amount = Math.abs(Integer.parseInt(args[2]));
        }

        ItemStack item = ability.getItem().clone();
        item.setAmount(amount);
        target.getInventory().addItem(item);

        sender.sendMessage(this.messages.text("PREFIX")
            + this.messages.text("ABILITIES.ABILITY_COMMAND.GIVE_ABILITY")
                .replace("<amount>", String.valueOf(amount))
                .replace("<ability>", item.getItemMeta().getDisplayName())
                .replace("<player>", target.getName()));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if(args.length != 2 || !sender.hasPermission("lazarus.ability")) return null;

        List<String> completions = new ArrayList<>();
        for(AbilityType type : this.abilities.getEnabledAbilities().keySet()) {
            String name = type.getName().toUpperCase();
            if(!name.startsWith(args[1].toUpperCase())) continue;
            completions.add(name);
        }
        return completions;
    }
}
