package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EnchantCommandHandler extends BaseCommandHandler {

    public EnchantCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.enchant", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        if(args.length < 2) {
            sender.sendMessage(this.message(BaseCommandMessage.ENCHANT_USAGE));
            return;
        }

        Player player = (Player) sender;
        ItemStack item = player.getItemInHand();

        if(item == null || item.getType() == Material.AIR) {
            player.sendMessage(this.message(BaseCommandMessage.ITEMS_NOT_HOLDING));
            return;
        }

        if(!this.checkNumber(player, args[1])) return;

        int level = Math.abs(Integer.parseInt(args[1]));

        if(level > 7 && !player.isOp()) {
            player.sendMessage(this.message(BaseCommandMessage.ENCHANT_NON_OP_LIMIT));
            return;
        }

        Enchantment enchantment = Enchantment.getByName(
            this.context().text().enchantId(args[0].toUpperCase()));

        if(enchantment == null) {
            player.sendMessage(this.message(BaseCommandMessage.ENCHANT_DOESNT_EXIST,
                "<name>", args[0]));
            return;
        }

        if(level == 0) {
            item.removeEnchantment(enchantment);
            player.sendMessage(this.message(BaseCommandMessage.ENCHANT_ENCHANT_REMOVED,
                "<item>", this.context().items().itemName(item),
                "<enchantment>", this.context().text().enchantName(enchantment)));
            return;
        }

        item.addUnsafeEnchantment(enchantment, level);
        player.sendMessage(this.message(BaseCommandMessage.ENCHANT_ENCHANTED,
            "<item>", this.context().items().itemName(item)));
    }

    @Override
    protected List<String> tabCompleteCommand(CommandSender sender, String label, String[] args) {
        if(args.length != 1) return Collections.emptyList();

        List<String> completions = new ArrayList<>();

        for(String enchantmentName : this.context().text().enchantmentNames()) {
            if(!enchantmentName.startsWith(args[0].toUpperCase())) continue;

            completions.add(enchantmentName);
        }

        return completions;
    }
}
