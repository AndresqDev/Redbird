package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.abilities.event.AbilityActivatedEvent;
import me.qiooip.lazarus.abilities.AbilityItem;
import me.qiooip.lazarus.abilities.event.ProjectileAbilityActivatedEvent;
import me.qiooip.lazarus.classes.event.PvpClassEquipEvent;
import me.qiooip.lazarus.classes.event.PvpClassUnequipEvent;
import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpEventConsumer;
import me.qiooip.lazarus.modules.pvp.api.PvpEvents;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.utils.ServerUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionEffectEvent;
import org.bukkit.potion.PotionEffect;

import java.util.Objects;

public final class LegacyPvpEvents implements PvpEvents, Listener {

    private final ListenerRegistrar listenerRegistrar;
    private PvpEventConsumer eventConsumer;
    private boolean bound;

    public LegacyPvpEvents(ListenerRegistrar listenerRegistrar) {
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    @Override
    public boolean fireAbilityActivated(Player player, Location location,
                                        me.qiooip.lazarus.modules.pvp.abilities.AbilityItem abilityItem,
                                        boolean projectileAbility) {
        AbilityItem legacyItem = this.legacyAbility(abilityItem);
        if(legacyItem == null) return false;

        AbilityActivatedEvent event = new AbilityActivatedEvent(player, location, legacyItem, projectileAbility);
        return event.isCancelled();
    }

    @Override
    public boolean fireProjectileAbilityActivated(Player player, Location location,
                                                  me.qiooip.lazarus.modules.pvp.abilities.AbilityItem abilityItem) {
        AbilityItem legacyItem = this.legacyAbility(abilityItem);
        if(legacyItem == null) return false;

        ProjectileAbilityActivatedEvent event = new ProjectileAbilityActivatedEvent(player, location, legacyItem);
        return event.isCancelled();
    }

    @Override
    public boolean firePvpClassEquip(Player player,
                                     me.qiooip.lazarus.modules.pvp.classes.PvpClass pvpClass) {
        PvpClass legacyClass = this.legacyClass(pvpClass);
        if(legacyClass == null) return false;

        PvpClassEquipEvent event = new PvpClassEquipEvent(player.getUniqueId(), legacyClass);
        return event.isCancelled();
    }

    @Override
    public void firePvpClassUnequip(Player player,
                                    me.qiooip.lazarus.modules.pvp.classes.PvpClass pvpClass) {
        PvpClass legacyClass = this.legacyClass(pvpClass);
        if(legacyClass == null) return;

        new PvpClassUnequipEvent(player.getUniqueId(), legacyClass);
    }

    private AbilityItem legacyAbility(me.qiooip.lazarus.modules.pvp.abilities.AbilityItem abilityItem) {
        return new AbilityItem(abilityItem);
    }

    private PvpClass legacyClass(me.qiooip.lazarus.modules.pvp.classes.PvpClass pvpClass) {
        return new PvpClass(pvpClass);
    }

    @Override
    public PotionEffect getPotionEffect(PotionEffectEvent event) {
        return ServerUtils.getEffect(event);
    }

    @Override
    public void bindFactionEvents(PvpEventConsumer consumer) {
        this.eventConsumer = Objects.requireNonNull(consumer, "consumer");
        if(!this.bound) {
            this.listenerRegistrar.register(this);
            this.bound = true;
        }
    }

    @Override
    public void unbindFactionEvents() {
        if(this.bound) {
            this.listenerRegistrar.unregister(this);
            this.bound = false;
        }
        this.eventConsumer = null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onFactionDisband(FactionDisbandEvent event) {
        if(this.eventConsumer == null) return;

        Faction faction = event.getFaction();
        this.eventConsumer.onFactionDisband(faction.getId(), faction instanceof PlayerFaction);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoinFaction(PlayerJoinFactionEvent event) {
        if(this.eventConsumer == null) return;

        this.eventConsumer.onPlayerJoinFaction(event.getFactionPlayer().getPlayer(),
            new LegacyPvpFaction(event.getFaction()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerLeaveFaction(PlayerLeaveFactionEvent event) {
        if(this.eventConsumer == null) return;

        this.eventConsumer.onPlayerLeaveFaction(event.getFactionPlayer().getPlayer(),
            new LegacyPvpFaction(event.getFaction()),
            event.getReason() == PlayerLeaveFactionEvent.LeaveReason.DISBAND);
    }
}
