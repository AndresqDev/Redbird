package me.qiooip.lazarus.modules.economy.bukkit.command;

import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.EconomyMessages;
import me.qiooip.lazarus.modules.economy.api.EconomySettings;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class EconomyCommand implements CommandHandler {

    private static final String PERMISSION = "lazarus.economy";

    private final EconomyApi economy;
    private final EconomyMessages messages;
    private final EconomySettings settings;
    private final Consumer<Runnable> asyncRunner;
    private final Function<String, OfflinePlayer> playerLookup;

    public EconomyCommand(
        EconomyApi economy,
        EconomyMessages messages,
        EconomySettings settings,
        Consumer<Runnable> asyncRunner
    ) {
        this(economy, messages, settings, asyncRunner, Bukkit::getOfflinePlayer);
    }

    public EconomyCommand(
        EconomyApi economy,
        EconomyMessages messages,
        EconomySettings settings,
        Consumer<Runnable> asyncRunner,
        Function<String, OfflinePlayer> playerLookup
    ) {
        this.economy = economy;
        this.messages = messages;
        this.settings = settings;
        this.asyncRunner = asyncRunner;
        this.playerLookup = playerLookup;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.COMMANDS_NO_PERMISSION));
            return true;
        }

        this.asyncRunner.accept(() -> this.handle(sender, args));
        return true;
    }

    private void handle(CommandSender sender, String[] args) {
        if (args.length < 3) {
            this.messages.adminUsage().forEach(sender::sendMessage);
            return;
        }

        OfflinePlayer target = this.playerLookup.apply(args[1]);
        if (!this.checkOfflinePlayer(sender, target, args[1])) return;

        if (!isInteger(args[2])) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.COMMANDS_INVALID_NUMBER));
            return;
        }
        int newAmount = Math.abs(Integer.parseInt(args[2]));

        switch (args[0].toLowerCase()) {
            case "give":
            case "add": {
                this.modifyBalance(sender, target, 1, newAmount);
                return;
            }
            case "remove": {
                this.modifyBalance(sender, target, 2, newAmount);
                return;
            }
            case "set": {
                this.modifyBalance(sender, target, 3, newAmount);
                return;
            }
            default: {
                this.messages.adminUsage().forEach(sender::sendMessage);
            }
        }
    }

    private void modifyBalance(CommandSender sender, OfflinePlayer target, int action, int newAmount) {
        int balance = this.economy.getBalance(target);

        switch (action) {
            case 1: {
                this.economy.setBalance(target, Math.min(this.settings.maxBalance(), balance + newAmount));
                break;
            }
            case 2: {
                this.economy.setBalance(target, Math.max(0, balance - newAmount));
                break;
            }
            case 3: {
                this.economy.setBalance(target, Math.min(this.settings.maxBalance(), newAmount));
            }
        }

        int newBalance = this.economy.getBalance(target);

        sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.BALANCE_CHANGED_STAFF)
            .replace("<player>", target.getName())
            .replace("<sender>", sender.getName())
            .replace("<amount>", String.valueOf(newBalance)));

        if (target.isOnline()) {
            target.getPlayer().sendMessage(this.messages.prefix()
                + this.messages.message(EconomyMessage.BALANCE_CHANGED)
                .replace("<sender>", sender.getName())
                .replace("<amount>", String.valueOf(newBalance)));
        }
    }

    private boolean checkOfflinePlayer(CommandSender sender, OfflinePlayer target, String name) {
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND)
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    private static boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException error) {
            return false;
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
