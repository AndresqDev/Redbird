package me.qiooip.lazarus.modules.pvp;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.pvp.abilities.AbilityItem;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.modules.pvp.api.PvpApi;
import me.qiooip.lazarus.modules.pvp.api.PvpClaims;
import me.qiooip.lazarus.modules.pvp.api.PvpClassType;
import me.qiooip.lazarus.modules.pvp.api.PvpClock;
import me.qiooip.lazarus.modules.pvp.api.PvpConfigFiles;
import me.qiooip.lazarus.modules.pvp.api.PvpEvents;
import me.qiooip.lazarus.modules.pvp.api.PvpFactions;
import me.qiooip.lazarus.modules.pvp.api.PvpItems;
import me.qiooip.lazarus.modules.pvp.api.PvpLoggerBait;
import me.qiooip.lazarus.modules.pvp.api.PvpMessages;
import me.qiooip.lazarus.modules.pvp.api.PvpMetadata;
import me.qiooip.lazarus.modules.pvp.api.PvpNms;
import me.qiooip.lazarus.modules.pvp.api.PvpPlayers;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpRandom;
import me.qiooip.lazarus.modules.pvp.api.PvpScheduler;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboards;
import me.qiooip.lazarus.modules.pvp.api.PvpServer;
import me.qiooip.lazarus.modules.pvp.api.PvpSettings;
import me.qiooip.lazarus.modules.pvp.api.PvpSotw;
import me.qiooip.lazarus.modules.pvp.api.PvpStaff;
import me.qiooip.lazarus.modules.pvp.api.PvpTimers;
import me.qiooip.lazarus.modules.pvp.bukkit.command.AbilityCommandHandler;
import me.qiooip.lazarus.modules.pvp.bukkit.command.AbilityTimerCommandHandler;
import me.qiooip.lazarus.modules.pvp.classes.PvpClass;
import me.qiooip.lazarus.modules.pvp.pvp.PvpService;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;
import java.util.Objects;

public final class PvpModule implements Module, PvpApi {

    private final PvpPorts ports;
    private final PvpService service;
    private final CommandRegistrar commandRegistrar;

    public PvpModule(
        PvpSettings settings,
        PvpConfigFiles config,
        PvpMessages messages,
        PvpTimers timers,
        PvpClaims claims,
        PvpFactions factions,
        PvpNms nms,
        PvpScheduler scheduler,
        PvpMetadata metadata,
        PvpItems items,
        PvpPlayers players,
        PvpServer server,
        PvpSotw sotw,
        PvpStaff staff,
        PvpScoreboards scoreboards,
        PvpLoggerBait loggerBait,
        PvpEvents events,
        PvpClock clock,
        PvpRandom random,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.ports = new PvpPorts(settings, config, messages, timers, claims, factions, nms,
            scheduler, metadata, items, players, server, sotw, staff, scoreboards, loggerBait,
            events, clock, random);
        this.service = new PvpService(this.ports, Objects.requireNonNull(listenerRegistrar,
            "listenerRegistrar"));
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
    }

    @Override
    public String name() {
        return "pvp";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("ability", Collections.singletonList("abilities"),
            new AbilityCommandHandler(this.service.abilities(), this.ports.messages(), this.ports.players()));
        this.commandRegistrar.register("abilitytimer", Collections.singletonList("abilitiestimer"),
            new AbilityTimerCommandHandler(this.service.abilities(), this.ports.messages(),
                this.ports.players(), this.ports.timers()));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    public PvpService service() {
        return this.service;
    }

    @Override
    public boolean isAbilityItem(ItemStack item) {
        return this.service.isAbilityItem(item);
    }

    @Override
    public AbilityItem getAbilityItem(ItemStack item) {
        return this.service.getAbilityItem(item);
    }

    @Override
    public AbilityItem getAbilityItemByType(AbilityType type) {
        return this.service.getAbilityItemByType(type);
    }

    @Override
    public int enderPearlCooldown(Player player, ItemStack itemInHand, int defaultCooldown) {
        return this.service.enderPearlCooldown(player, itemInHand, defaultCooldown);
    }

    @Override
    public boolean enderPearlActivatesTimer(ItemStack itemInHand) {
        return this.service.enderPearlActivatesTimer(itemInHand);
    }

    @Override
    public ItemStack refundEnderPearlAbility(Player player, String abilityType) {
        return this.service.refundEnderPearlAbility(player, abilityType);
    }

    @Override
    public boolean isArmorHidden(Player player) {
        return this.service.isArmorHidden(player);
    }

    @Override
    public void reapplyHiddenArmor(Player viewer) {
        this.service.reapplyHiddenArmor(viewer);
    }

    @Override
    public void removePlayerPotionEffect(Player player, PotionEffectType type) {
        this.service.removePlayerPotionEffect(player, type);
    }

    @Override
    public PvpClass getWarmupOrActivePvpClass(Player player) {
        return this.service.getWarmupOrActivePvpClass(player);
    }

    @Override
    public PvpClass getActivePvpClass(Player player) {
        return this.service.getActivePvpClass(player);
    }

    @Override
    public boolean sendMinerEffectInfo(CommandSender sender) {
        return this.service.sendMinerEffectInfo(sender);
    }
}
