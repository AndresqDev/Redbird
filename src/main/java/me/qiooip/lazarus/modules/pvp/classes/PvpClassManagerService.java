package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.classes.event.PvpClassEquipEvent;
import me.qiooip.lazarus.classes.event.PvpClassUnequipEvent;
import me.qiooip.lazarus.modules.pvp.api.PvpEventConsumer;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpPotions;
import me.qiooip.lazarus.modules.pvp.domain.PotionEffectDecision;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.EquipmentSetEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class PvpClassManagerService implements Listener, PvpPotions, PvpEventConsumer {

    private final PvpPorts ports;
    private final ListenerRegistrar listenerRegistrar;
    private final PotionEffectRestorer potionEffectRestorer;
    private final Map<String, PvpClass> pvpClasses;
    private final List<PvpClass> classOrder;
    private boolean started;

    public PvpClassManagerService(PvpPorts ports, ListenerRegistrar listenerRegistrar) {
        this.ports = Objects.requireNonNull(ports, "ports");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.pvpClasses = new HashMap<>();
        this.classOrder = new ArrayList<>();
        this.potionEffectRestorer = new PotionEffectRestorer(this, ports);

        if(ports.settings().archerActivated()) {
            this.registerPvpClass("Archer", new Archer(this, ports));
        }
        if(ports.settings().bardActivated()) {
            this.registerPvpClass("Bard", new Bard(this, ports));
        }
        if(ports.settings().minerActivated()) {
            this.registerPvpClass("Miner", new Miner(this, ports));
        }
        if(ports.settings().rogueActivated()) {
            this.registerPvpClass("Rogue", new Rogue(this, ports));
        }
        if(ports.settings().mageActivated()) {
            this.registerPvpClass("Mage", new Mage(this, ports));
        }
        if(ports.settings().bomberActivated()) {
            this.registerPvpClass("Bomber", new Bomber(this, ports));
        }
    }

    public void start() {
        if(this.started) return;

        this.listenerRegistrar.register(this.potionEffectRestorer);
        for(PvpClass pvpClass : this.classOrder) {
            this.listenerRegistrar.register(pvpClass);
        }

        for(Player player : this.ports.players().onlinePlayers()) {
            this.removeInfiniteEffects(player);
            for(PvpClass pvpClass : this.pvpClasses.values()) {
                pvpClass.checkEquipmentChange(player);
            }
        }

        this.listenerRegistrar.register(this);
        this.ports.events().bindFactionEvents(this);
        this.started = true;
    }

    public void stop() {
        if(this.started) {
            this.ports.events().unbindFactionEvents();
            this.listenerRegistrar.unregister(this);
            for(PvpClass pvpClass : this.classOrder) {
                this.listenerRegistrar.unregister(pvpClass);
            }
            this.listenerRegistrar.unregister(this.potionEffectRestorer);
            this.started = false;
        }

        for(PvpClass pvpClass : this.pvpClasses.values()) {
            pvpClass.disable();
        }
        this.pvpClasses.clear();
        this.classOrder.clear();
        this.potionEffectRestorer.disable();
    }

    public void registerPvpClass(String name, PvpClass pvpClass) {
        PvpClass current = this.pvpClasses.get(name);
        if(current != null) {
            current.disable();
        }

        this.pvpClasses.put(name, pvpClass);
        if(!this.classOrder.contains(pvpClass)) {
            this.classOrder.add(pvpClass);
        }
    }

    public PvpClass getPvpClassByName(String name) {
        return this.pvpClasses.get(name);
    }

    public PvpClass getActivePvpClass(Player player) {
        for(PvpClass pvpClass : this.pvpClasses.values()) {
            if(pvpClass.isActive(player)) return pvpClass;
        }
        return null;
    }

    public PvpClass getWarmupOrActivePvpClass(Player player) {
        for(PvpClass pvpClass : this.pvpClasses.values()) {
            if(pvpClass.isWarmupOrActive(player)) return pvpClass;
        }
        return null;
    }

    private void increaseFactionLimit(PvpClass pvpClass, PvpFaction faction) {
        Map<UUID, Integer> factionLimit = pvpClass.getFactionLimit();
        factionLimit.put(faction.id(), factionLimit.getOrDefault(faction.id(), 0) + 1);
    }

    private void decreaseFactionLimit(PvpClass pvpClass, PvpFaction faction) {
        Map<UUID, Integer> factionLimit = pvpClass.getFactionLimit();
        factionLimit.put(faction.id(), factionLimit.getOrDefault(faction.id(), 1) - 1);
    }

    private void removeInfiniteEffects(Player player) {
        for(PotionEffect effect : player.getActivePotionEffects()) {
            if(effect.getDuration() < PotionEffectDecision.INFINITE_DURATION) continue;
            player.removePotionEffect(effect.getType());
        }
    }

    @Override
    public void addPotionEffect(Player player, PotionEffect toAdd) {
        if(!player.hasPotionEffect(toAdd.getType())) {
            this.ports.nms().addPotionEffect(player, toAdd);
            return;
        }

        PotionEffect effect = this.ports.nms().getPotionEffect(player, toAdd.getType());
        if(!PotionEffectDecision.shouldApply(toAdd.getAmplifier(), toAdd.getDuration(),
            effect.getAmplifier(), effect.getDuration())) {
            return;
        }

        this.ports.nms().addPotionEffect(player, toAdd);
    }

    @Override
    public void removePlayerEffect(Player player, PotionEffectType type) {
        this.potionEffectRestorer.removePlayerEffect(player, type);
    }

    @Override
    public boolean hasActivePvpClass(Player player) {
        return this.getActivePvpClass(player) != null;
    }

    public PotionEffectRestorer getPotionEffectRestorer() {
        return this.potionEffectRestorer;
    }

    public Map<String, PvpClass> getPvpClasses() {
        return this.pvpClasses;
    }

    public List<PvpClass> getClassOrder() {
        return this.classOrder;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPvpClassEquip(PvpClassEquipEvent event) {
        PvpClass pvpClass = this.pvpClasses.get(event.getPvpClass().getName());
        if(pvpClass == null) return;

        if(this.handlePvpClassEquip(event.getPlayer(), pvpClass)) {
            event.setCancelled(true);
        }
    }

    public boolean handlePvpClassEquip(UUID playerUuid, PvpClass pvpClass) {
        if(pvpClass instanceof Bard) {
            ((Bard) pvpClass).getBardPowers().put(playerUuid, new Bard.BardPower(this.ports));
        }

        if(pvpClass instanceof Mage) {
            ((Mage) pvpClass).getMagePowers().put(playerUuid, new Mage.MagePower(this.ports));
        }

        PvpFaction faction = this.ports.factions().playerFaction(playerUuid);
        if(faction == null) return false;

        if(pvpClass.isAtFactionLimit(faction)) {
            Player player = this.ports.players().getPlayer(playerUuid);
            if(player != null) {
                player.sendMessage(this.ports.messages().text("FACTION_PREFIX")
                    + this.ports.messages().text("FACTIONS.PVP_CLASS_LIMIT.DENY_EQUIP")
                        .replace("<pvpClass>", pvpClass.getName()));
            }
            return true;
        }

        this.increaseFactionLimit(pvpClass, faction);
        return false;
    }

    @EventHandler
    public void onPvpClassUnequip(PvpClassUnequipEvent event) {
        PvpClass pvpClass = this.pvpClasses.get(event.getPvpClass().getName());
        if(pvpClass == null) return;

        this.handlePvpClassUnequip(event.getPlayer(), pvpClass);
    }

    public void handlePvpClassUnequip(UUID playerUuid, PvpClass pvpClass) {
        if(pvpClass instanceof Bard) {
            ((Bard) pvpClass).getBardPowers().remove(playerUuid);
        }

        if(pvpClass instanceof Mage) {
            ((Mage) pvpClass).getMagePowers().remove(playerUuid);
        }

        PvpFaction faction = this.ports.factions().playerFaction(playerUuid);
        if(faction == null) return;

        this.decreaseFactionLimit(pvpClass, faction);
    }

    @Override
    public void onFactionDisband(UUID factionId, boolean playerFaction) {
        if(!playerFaction) return;

        for(PvpClass pvpClass : this.pvpClasses.values()) {
            pvpClass.getFactionLimit().remove(factionId);
        }
    }

    @Override
    public void onPlayerJoinFaction(Player player, PvpFaction faction) {
        PvpClass pvpClass = this.getActivePvpClass(player);
        if(pvpClass == null) return;

        if(pvpClass.isAtFactionLimit(faction)) {
            pvpClass.deactivateClass(player, false);
            player.sendMessage(this.ports.messages().text("FACTION_PREFIX")
                + this.ports.messages().text("FACTIONS.PVP_CLASS_LIMIT.CLASS_DEACTIVATED")
                    .replace("<pvpClass>", pvpClass.getName()));
            return;
        }

        this.increaseFactionLimit(pvpClass, faction);
    }

    @Override
    public void onPlayerLeaveFaction(Player player, PvpFaction faction, boolean disbandReason) {
        if(disbandReason) return;
        if(player == null) return;

        PvpClass pvpClass = this.getActivePvpClass(player);
        if(pvpClass == null) return;

        this.decreaseFactionLimit(pvpClass, faction);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if(event.getItem().getType() != Material.MILK_BUCKET) return;

        this.ports.scheduler().sync(() -> {
            Player player = event.getPlayer();
            if(player == null) return;

            PvpClass pvpClass = this.getActivePvpClass(player);
            if(pvpClass == null) return;

            for(PotionEffect effect : pvpClass.getEffects()) {
                this.ports.nms().addPotionEffect(player, effect);
            }

            if(pvpClass instanceof Miner) {
                Miner miner = (Miner) pvpClass;
                int diamondsMined = player.getStatistic(Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
                for(Miner.DiamondData data : miner.getDiamondData(diamondsMined)) {
                    for(PotionEffect effect : data.getEffects()) {
                        this.ports.nms().addPotionEffect(player, effect);
                    }
                }
            }
        });
    }

    @EventHandler
    public void onEquipmentSet(EquipmentSetEvent event) {
        Player player = (Player) event.getHumanEntity();
        for(PvpClass pvpClass : this.pvpClasses.values()) {
            pvpClass.checkEquipmentChange(player);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.removeInfiniteEffects(player);
        this.potionEffectRestorer.cachePlayerEffects(player);

        if(player.hasPlayedBefore()) {
            for(PvpClass pvpClass : this.pvpClasses.values()) {
                pvpClass.checkEquipmentChange(player);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        this.potionEffectRestorer.removeEffectCache(player);

        for(PvpClass pvpClass : this.pvpClasses.values()) {
            if(this.ports.timers().isWarmupActive(player, pvpClass.getName())) {
                this.ports.timers().cancelWarmup(player, pvpClass.getName());
                return;
            }
        }

        PvpClass pvpClass = this.getActivePvpClass(player);
        if(pvpClass != null) {
            pvpClass.deactivateClass(player, false);

            if(pvpClass instanceof Bard) {
                ((Bard) pvpClass).removePlayerMessageDelays(player);
            }
        }
    }
}
