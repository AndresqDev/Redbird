package me.qiooip.lazarus.modules.economy.bukkit;

import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.EconomySettings;
import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class EconomyService implements EconomyApi {

    private final ProfilesApi profiles;
    private final EconomySettings settings;

    public EconomyService(ProfilesApi profiles, EconomySettings settings) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public int getBalance(OfflinePlayer player) {
        return this.profiles.getUserdata(player).getBalance();
    }

    @Override
    public void addBalance(OfflinePlayer player, int amount) {
        this.setBalance(player, this.getBalance(player) + amount);
    }

    @Override
    public void removeBalance(OfflinePlayer player, int amount) {
        this.setBalance(player, this.getBalance(player) - amount);
    }

    @Override
    public void setBalance(OfflinePlayer player, int amount) {
        this.profiles.getUserdata(player).changeBalance(amount);
    }

    @Override
    public TransactionResult depositBalance(OfflinePlayer player, int amount) {
        if (amount <= 0) {
            return TransactionResult.INVALID_AMOUNT;
        }

        if (this.getBalance(player) + amount > this.settings.maxBalance()) {
            return TransactionResult.MAX_BALANCE;
        }

        this.addBalance(player, amount);
        return TransactionResult.SUCCESS;
    }

    @Override
    public TransactionResult withdrawBalance(OfflinePlayer player, int amount) {
        if (amount <= 0) {
            return TransactionResult.INVALID_AMOUNT;
        }

        if (this.getBalance(player) < amount) {
            return TransactionResult.MIN_BALANCE;
        }

        this.removeBalance(player, amount);
        return TransactionResult.SUCCESS;
    }

    @Override
    public TransactionResult transferBalance(Player player, OfflinePlayer target, int amount) {
        if (amount <= 0) {
            return TransactionResult.INVALID_AMOUNT;
        }

        if (this.getBalance(player) < amount) {
            return TransactionResult.MIN_BALANCE;
        }

        if (this.getBalance(target) + amount > this.settings.maxBalance()) {
            return TransactionResult.MAX_BALANCE;
        }

        this.removeBalance(player, amount);
        this.addBalance(target, amount);

        return TransactionResult.SUCCESS;
    }
}
