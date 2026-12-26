package me.qiooip.lazarus.modules.pvp.pvp;

import me.qiooip.lazarus.modules.pvp.abilities.AbilitiesService;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.classes.Miner;
import me.qiooip.lazarus.modules.pvp.classes.PvpClass;
import me.qiooip.lazarus.modules.pvp.classes.PvpClassManagerService;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.util.Objects;

public final class PvpService implements PvpApi {

    private final PvpPorts ports;
    private final ListenerRegistrar listenerRegistrar;
    private final PvpClassManagerService classManager;
    private final AbilitiesService abilities;
    private boolean started;

    public PvpService(PvpPorts ports, ListenerRegistrar listenerRegistrar) {
        this.ports = Objects.requireNonNull(ports, "ports");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.classManager = new PvpClassManagerService(ports, listenerRegistrar);
        this.abilities = new AbilitiesService(ports, this.classManager, listenerRegistrar);
    }

    public void start() {
        if(this.started) return;

        this.classManager.start();
        this.abilities.start();
        this.started = true;
    }

    public void stop() {
        if(this.started) {
            this.abilities.stop();
            this.classManager.stop();
            this.started = false;
        }
    }

    public PvpClassManagerService classes() {
        return this.classManager;
    }

    public AbilitiesService abilities() {
        return this.abilities;
    }

    @Override
    public boolean isAbilityItem(ItemStack item) {
        return this.abilities.isAbilityItem(item);
    }

    @Override
    public AbilityItem getAbilityItem(ItemStack item) {
        return this.abilities.getAbilityItem(item);
    }

    @Override
    public AbilityItem getAbilityItemByType(AbilityType type) {
        return this.abilities.getAbilityItemByType(type);
    }

    @Override
    public int enderPearlCooldown(Player player, ItemStack itemInHand, int defaultCooldown) {
        return this.abilities.enderPearlCooldown(player, itemInHand, defaultCooldown);
    }

    @Override
    public boolean enderPearlActivatesTimer(ItemStack itemInHand) {
        return this.abilities.enderPearlActivatesTimer(itemInHand);
    }

    @Override
    public ItemStack refundEnderPearlAbility(Player player, String abilityType) {
        return this.abilities.refundEnderPearlAbility(player, abilityType);
    }

    @Override
    public boolean isArmorHidden(Player player) {
        return this.abilities.isArmorHidden(player);
    }

    @Override
    public void reapplyHiddenArmor(Player viewer) {
        this.abilities.reapplyHiddenArmor(viewer);
    }

    @Override
    public void removePlayerPotionEffect(Player player, PotionEffectType type) {
        this.classManager.removePlayerEffect(player, type);
    }

    @Override
    public PvpClass getWarmupOrActivePvpClass(Player player) {
        return this.classManager.getWarmupOrActivePvpClass(player);
    }

    @Override
    public PvpClass getActivePvpClass(Player player) {
        return this.classManager.getActivePvpClass(player);
    }

    @Override
    public boolean sendMinerEffectInfo(CommandSender sender) {
        PvpClass pvpClass = this.classManager.getPvpClassByName("Miner");
        if(!(pvpClass instanceof Miner)) return false;

        ((Miner) pvpClass).sendEffectInfo(sender);
        return true;
    }
}
