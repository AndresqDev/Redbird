package me.qiooip.lazarus.modules.goldenapple.support;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeGoldenAppleTimers implements GoldenAppleTimers {

    public final Set<Player> normalActive = new HashSet<>();
    public final Set<Player> enchantedActive = new HashSet<>();
    public final List<Player> activatedNormal = new ArrayList<>();
    public final List<Player> activatedEnchanted = new ArrayList<>();
    public final List<Player> normalTimeLeftChecked = new ArrayList<>();
    public final List<Player> normalDynamicChecked = new ArrayList<>();
    public final List<Player> enchantedDynamicChecked = new ArrayList<>();
    public String normalTimeLeft = "NTL";
    public String normalDynamicTimeLeft = "NDT";
    public String enchantedDynamicTimeLeft = "EDT";

    @Override
    public boolean isNormalActive(Player player) {
        return this.normalActive.contains(player);
    }

    @Override
    public void activateNormal(Player player) {
        this.activatedNormal.add(player);
        this.normalActive.add(player);
    }

    @Override
    public String normalTimeLeft(Player player) {
        this.normalTimeLeftChecked.add(player);
        return this.normalTimeLeft;
    }

    @Override
    public String normalDynamicTimeLeft(Player player) {
        this.normalDynamicChecked.add(player);
        return this.normalDynamicTimeLeft;
    }

    @Override
    public boolean isEnchantedActive(Player player) {
        return this.enchantedActive.contains(player);
    }

    @Override
    public void activateEnchanted(Player player) {
        this.activatedEnchanted.add(player);
        this.enchantedActive.add(player);
    }

    @Override
    public String enchantedDynamicTimeLeft(Player player) {
        this.enchantedDynamicChecked.add(player);
        return this.enchantedDynamicTimeLeft;
    }
}
