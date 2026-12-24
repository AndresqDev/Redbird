package me.qiooip.lazarus.modules.economy.bukkit.command;

import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.EconomyMessages;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class BalanceCommand implements CommandHandler {

    private final EconomyApi economy;
    private final EconomyMessages messages;
    private final Consumer<Runnable> asyncRunner;
    private final Function<String, OfflinePlayer> playerLookup;

    public BalanceCommand(EconomyApi economy, EconomyMessages messages, Consumer<Runnable> asyncRunner) {
        this(economy, messages, asyncRunner, Bukkit::getOfflinePlayer);
    }

    public BalanceCommand(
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
        this.asyncRunner.accept(() -> this.handle(sender, args));
        return true;
    }

    private void handle(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (sender instanceof ConsoleCommandSender) {
                sender.sendMessage(this.messages.prefix()
                    + this.messages.message(EconomyMessage.COMMANDS_FOR_PLAYERS_ONLY));
                return;
            }

            Player player = (Player) sender;

            sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.BALANCE_SELF)
                .replace("<amount>", String.valueOf(this.economy.getBalance(player))));
            return;
        }

        OfflinePlayer target = this.playerLookup.apply(args[0]);
        if (!this.checkOfflinePlayer(sender, target, args[0])) return;

        sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.BALANCE_OTHERS)
            .replace("<player>", target.getName())
            .replace("<amount>", String.valueOf(this.economy.getBalance(target))));
    }

    private boolean checkOfflinePlayer(CommandSender sender, OfflinePlayer target, String name) {
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND)
                .replace("<player>", name));
            return false;
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return null;
    }
}
