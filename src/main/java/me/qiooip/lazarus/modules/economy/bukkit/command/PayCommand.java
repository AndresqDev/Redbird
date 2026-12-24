package me.qiooip.lazarus.modules.economy.bukkit.command;

import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.EconomyMessages;
import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class PayCommand implements CommandHandler {

    private final EconomyApi economy;
    private final EconomyMessages messages;
    private final Consumer<Runnable> asyncRunner;
    private final Function<String, OfflinePlayer> playerLookup;

    public PayCommand(EconomyApi economy, EconomyMessages messages, Consumer<Runnable> asyncRunner) {
        this(economy, messages, asyncRunner, Bukkit::getOfflinePlayer);
    }

    public PayCommand(
        EconomyApi economy,
        EconomyMessages messages,
        Consumer<Runnable> asyncRunner,
        Function<String, OfflinePlayer> playerLookup
    ) {
        this.economy = economy;
        this.messages = messages;
        this.asyncRunner = asyncRunner;
        this.playerLookup = playerLookup;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix()
                + this.messages.message(EconomyMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return true;
        }

        this.asyncRunner.accept(() -> this.handle(sender, args));
        return true;
    }

    private void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if (args.length < 2) {
            player.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.PAY_USAGE));
            return;
        }

        OfflinePlayer target = this.playerLookup.apply(args[0]);
        if (!this.checkOfflinePlayer(sender, target, args[0])) return;

        if (player == target) {
            player.sendMessage(this.messages.prefix()
                + this.messages.message(EconomyMessage.CANNOT_SEND_TO_YOURSELF));
            return;
        }

        if (!isInteger(args[1]) && !args[1].equalsIgnoreCase("all")) {
            player.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        int amount = args[1].equalsIgnoreCase("all") ? this.economy.getBalance(player)
            : Integer.parseInt(args[1]);

        TransactionResult result = this.economy.transferBalance(player, target, amount);
        this.transactionMessage(player, target, result, String.valueOf(amount));
    }

    private boolean checkOfflinePlayer(CommandSender sender, OfflinePlayer target, String name) {
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND)
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    private void transactionMessage(Player player, OfflinePlayer target, TransactionResult result, String amount) {
        switch (result) {
            case INVALID_AMOUNT: {
                player.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.TRANSACTION_INVALID_AMOUNT));
                return;
            }
            case MAX_BALANCE: {
                player.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.TRANSACTION_MAX_AMOUNT)
                    .replace("<player>", target.getName()));
                return;
            }
            case MIN_BALANCE: {
                player.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.TRANSACTION_MIN_AMOUNT));
                return;
            }
            case SUCCESS: {
                player.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.TRANSACTION_SUCCESS_SELF)
                    .replace("<player>", target.getName())
                    .replace("<amount>", amount));

                if (target.isOnline()) {
                    Player targetPlayer = target.getPlayer();

                    targetPlayer.sendMessage(this.messages.prefix()
                        + this.messages.message(EconomyMessage.TRANSACTION_SUCCESS_OTHERS)
                        .replace("<player>", player.getName())
                        .replace("<amount>", amount));
                }
            }
        }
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
