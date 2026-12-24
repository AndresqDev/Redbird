package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeEconomyApi implements EconomyApi {

    private final Map<UUID, Integer> balances = new HashMap<>();
    private final List<String> calls = new ArrayList<>();
    private final List<Integer> setAmounts = new ArrayList<>();
    private int transferCalls;
    private Player lastTransferPlayer;
    private OfflinePlayer lastTransferTarget;
    private int lastTransferAmount;
    private TransactionResult transferResult = TransactionResult.SUCCESS;

    public void putBalance(OfflinePlayer player, int amount) {
        this.balances.put(player.getUniqueId(), amount);
    }

    public int balanceOf(OfflinePlayer player) {
        return this.balances.getOrDefault(player.getUniqueId(), 0);
    }

    public List<String> calls() {
        return this.calls;
    }

    public List<Integer> setAmounts() {
        return this.setAmounts;
    }

    public int transferCalls() {
        return this.transferCalls;
    }

    public Player lastTransferPlayer() {
        return this.lastTransferPlayer;
    }

    public OfflinePlayer lastTransferTarget() {
        return this.lastTransferTarget;
    }

    public int lastTransferAmount() {
        return this.lastTransferAmount;
    }

    public void transferResult(TransactionResult transferResult) {
        this.transferResult = transferResult;
    }

    @Override
    public int getBalance(OfflinePlayer player) {
        this.calls.add("get:" + player.getName());
        return this.balances.getOrDefault(player.getUniqueId(), 0);
    }

    @Override
    public void addBalance(OfflinePlayer player, int amount) {
        this.calls.add("add:" + player.getName() + ":" + amount);
        this.balances.put(player.getUniqueId(), this.balanceOf(player) + amount);
    }

    @Override
    public void removeBalance(OfflinePlayer player, int amount) {
        this.calls.add("remove:" + player.getName() + ":" + amount);
        this.balances.put(player.getUniqueId(), this.balanceOf(player) - amount);
    }

    @Override
    public void setBalance(OfflinePlayer player, int amount) {
        this.calls.add("set:" + player.getName() + ":" + amount);
        this.setAmounts.add(amount);
        this.balances.put(player.getUniqueId(), amount);
    }

    @Override
    public TransactionResult depositBalance(OfflinePlayer player, int amount) {
        throw new UnsupportedOperationException("depositBalance");
    }

    @Override
    public TransactionResult withdrawBalance(OfflinePlayer player, int amount) {
        throw new UnsupportedOperationException("withdrawBalance");
    }

    @Override
    public TransactionResult transferBalance(Player player, OfflinePlayer target, int amount) {
        this.transferCalls++;
        this.lastTransferPlayer = player;
        this.lastTransferTarget = target;
        this.lastTransferAmount = amount;
        this.calls.add("transfer:" + player.getName() + ":" + target.getName() + ":" + amount);
        return this.transferResult;
    }
}
