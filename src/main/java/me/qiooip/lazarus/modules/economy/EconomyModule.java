package me.qiooip.lazarus.modules.economy;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.EconomyMessages;
import me.qiooip.lazarus.modules.economy.api.EconomySettings;
import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import me.qiooip.lazarus.modules.economy.bukkit.EconomyService;
import me.qiooip.lazarus.modules.economy.bukkit.command.BalanceCommand;
import me.qiooip.lazarus.modules.economy.bukkit.command.EconomyCommand;
import me.qiooip.lazarus.modules.economy.bukkit.command.PayCommand;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.function.Consumer;

public final class EconomyModule implements Module, EconomyApi {

    private final EconomyService service;
    private final EconomyMessages messages;
    private final EconomySettings settings;
    private final CommandRegistrar commandRegistrar;
    private final Consumer<Runnable> asyncRunner;

    private boolean active;

    public EconomyModule(
        ProfilesApi profiles,
        EconomyMessages messages,
        EconomySettings settings,
        CommandRegistrar commandRegistrar,
        Consumer<Runnable> asyncRunner
    ) {
        this.service = new EconomyService(profiles, settings);
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.asyncRunner = Objects.requireNonNull(asyncRunner, "asyncRunner");
    }

    @Override
    public String name() {
        return "economy";
    }

    @Override
    public void start() {
        this.commandRegistrar.register("balance", Arrays.asList("bal", "money"),
            new BalanceCommand(this.service, this.messages, this.asyncRunner));
        this.commandRegistrar.register("pay", Collections.emptyList(),
            new PayCommand(this.service, this.messages, this.asyncRunner));
        this.commandRegistrar.register("economy", Arrays.asList("eco", "econ"),
            new EconomyCommand(this.service, this.messages, this.settings, this.asyncRunner));
        this.active = true;
    }

    @Override
    public void stop() {
        this.active = false;
    }

    @Override
    public int getBalance(OfflinePlayer player) {
        return this.service.getBalance(player);
    }

    @Override
    public void addBalance(OfflinePlayer player, int amount) {
        this.service.addBalance(player, amount);
    }

    @Override
    public void removeBalance(OfflinePlayer player, int amount) {
        this.service.removeBalance(player, amount);
    }

    @Override
    public void setBalance(OfflinePlayer player, int amount) {
        this.service.setBalance(player, amount);
    }

    @Override
    public TransactionResult depositBalance(OfflinePlayer player, int amount) {
        return this.service.depositBalance(player, amount);
    }

    @Override
    public TransactionResult withdrawBalance(OfflinePlayer player, int amount) {
        return this.service.withdrawBalance(player, amount);
    }

    @Override
    public TransactionResult transferBalance(Player player, OfflinePlayer target, int amount) {
        return this.service.transferBalance(player, target, amount);
    }
}
