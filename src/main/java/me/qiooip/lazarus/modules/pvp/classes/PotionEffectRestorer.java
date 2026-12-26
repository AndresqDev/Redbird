package me.qiooip.lazarus.modules.pvp.classes;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.domain.PotionEffectDecision;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.entity.PotionEffectRemoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

public class PotionEffectRestorer implements Listener {

    private final PvpClassManagerService manager;
    private final PvpPorts ports;
    private final Table<UUID, PotionEffectType, EffectRestore> restorers;
    private final Map<UUID, EffectCache[]> playerEffectCache;

    public PotionEffectRestorer(PvpClassManagerService manager, PvpPorts ports) {
        this.manager = manager;
        this.ports = ports;
        this.restorers = HashBasedTable.create();
        this.playerEffectCache = new HashMap<>();

        for(Player player : ports.players().onlinePlayers()) {
            this.cachePlayerEffects(player);
        }
    }

    public void disable() {
        this.restorers.clear();
        this.playerEffectCache.clear();
    }

    public EffectCache[] getCachedEffects(Player player) {
        return this.playerEffectCache.get(player.getUniqueId());
    }

    public void removeEffectCache(Player player) {
        this.playerEffectCache.remove(player.getUniqueId());
    }

    public PotionEffect getPotionEffectToRestore(Player player, PotionEffectType effectType) {
        EffectRestore effectRestore = this.restorers.remove(player.getUniqueId(), effectType);
        return effectRestore != null && effectRestore.getCondition().test(player)
            ? effectRestore.getEffect() : null;
    }

    private void queueEffectRestore(Player player, PotionEffect toAdd, PotionEffect current) {
        if(!PotionEffectDecision.shouldQueueRestore(toAdd.getAmplifier(), toAdd.getDuration(),
            current.getAmplifier(), current.getDuration())) return;

        this.restorers.put(player.getUniqueId(), current.getType(), this.createEffectRestore(player, current));
    }

    private EffectRestore createEffectRestore(Player player, PotionEffect current) {
        PvpClass pvpClass = this.manager.getActivePvpClass(player);
        Predicate<Player> condition = futurePlayer -> true;

        if(current.getDuration() > PotionEffectDecision.INFINITE_DURATION && pvpClass != null) {
            condition = futurePlayer -> pvpClass.isActive(futurePlayer);
        }

        return new EffectRestore(current, condition);
    }

    private PotionEffect correctEffectDuration(EffectCache effectCache) {
        PotionEffect current = effectCache.getEffect();
        long cacheTimestamp = effectCache.getCacheTimestamp();
        int tickDifference = (int) (Math.abs(this.ports.clock().currentTimeMillis() - cacheTimestamp) / 50L);
        return new PotionEffect(current.getType(), current.getDuration() - tickDifference,
            current.getAmplifier());
    }

    private void handleEffectRestore(Player player, PotionEffectType effectType) {
        PotionEffect effect = this.getPotionEffectToRestore(player, effectType);
        if(effect == null) return;

        this.ports.scheduler().sync(() -> this.ports.nms().addPotionEffect(player, effect));
    }

    private EffectCache getPlayerCachedEffect(Player player, PotionEffectType effectType) {
        EffectCache[] effectCache = this.getCachedEffects(player);
        return effectCache != null ? effectCache[effectType.getId() - 1] : null;
    }

    public void cachePlayerEffects(Player player) {
        Collection<PotionEffect> currentEffects = player.getActivePotionEffects();
        EffectCache[] effectCache = new EffectCache[23];
        long currentTime = this.ports.clock().currentTimeMillis();

        for(PotionEffect potionEffect : currentEffects) {
            effectCache[potionEffect.getType().getId() - 1] = new EffectCache(potionEffect, currentTime);
        }

        this.playerEffectCache.put(player.getUniqueId(), effectCache);
    }

    private void addPotionEffectToCache(Player player, PotionEffect potionEffect) {
        if(potionEffect == null) return;

        EffectCache[] effectCache = this.getCachedEffects(player);
        if(effectCache == null) return;

        EffectCache cached = effectCache[potionEffect.getType().getId() - 1];
        long currentTime = this.ports.clock().currentTimeMillis();

        if(cached != null) {
            cached.setEffect(potionEffect);
            cached.setCacheTimestamp(currentTime);
        } else {
            effectCache[potionEffect.getType().getId() - 1] = new EffectCache(potionEffect, currentTime);
        }
    }

    private void removePotionEffectFromCache(Player player, PotionEffectType effectType) {
        EffectCache[] effectCache = this.getCachedEffects(player);
        if(effectCache == null) return;

        EffectCache cached = effectCache[effectType.getId() - 1];
        if(cached != null) {
            cached.setEffect(null);
        }
    }

    public void removePlayerEffect(Player player, PotionEffectType effectType) {
        PotionEffect effectToRestore = this.getPotionEffectToRestore(player, effectType);

        if(effectToRestore == null) {
            player.removePotionEffect(effectType);
        } else {
            this.removePotionEffectFromCache(player, effectType);
            this.ports.nms().addPotionEffect(player, effectToRestore);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionEffectAdd(PotionEffectAddEvent event) {
        if(!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        PotionEffect toAdd = this.ports.events().getPotionEffect(event);
        EffectCache effectCache = this.getPlayerCachedEffect(player, toAdd.getType());

        if(effectCache != null && effectCache.getEffect() != null) {
            PotionEffect newEffect = this.correctEffectDuration(effectCache);
            this.queueEffectRestore(player, toAdd, newEffect);
        }

        this.addPotionEffectToCache(player, toAdd);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionEffectExpire(PotionEffectExpireEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        PotionEffectType effectType = this.ports.events().getPotionEffect(event).getType();

        this.handleEffectRestore(player, effectType);
        this.removePotionEffectFromCache(player, effectType);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionEffectRemove(PotionEffectRemoveEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        UUID uuid = event.getEntity().getUniqueId();
        PotionEffectType effectType = this.ports.events().getPotionEffect(event).getType();

        this.ports.scheduler().sync(() -> {
            Player player = this.ports.players().getPlayer(uuid);
            if(player == null) return;

            if(!player.hasPotionEffect(effectType)) {
                this.removePotionEffectFromCache(player, effectType);
            } else {
                this.addPotionEffectToCache(player,
                    this.ports.nms().getPotionEffect(player, effectType));
            }
        });
    }

    public static class EffectRestore {

        private final PotionEffect effect;
        private final Predicate<Player> condition;

        public EffectRestore(PotionEffect effect, Predicate<Player> condition) {
            this.effect = effect;
            this.condition = condition;
        }

        public PotionEffect getEffect() { return this.effect; }
        public Predicate<Player> getCondition() { return this.condition; }
    }

    public static class EffectCache {

        private PotionEffect effect;
        private long cacheTimestamp;

        public EffectCache(PotionEffect effect, long cacheTimestamp) {
            this.effect = effect;
            this.cacheTimestamp = cacheTimestamp;
        }

        public PotionEffect getEffect() { return this.effect; }
        public void setEffect(PotionEffect effect) { this.effect = effect; }
        public long getCacheTimestamp() { return this.cacheTimestamp; }
        public void setCacheTimestamp(long cacheTimestamp) { this.cacheTimestamp = cacheTimestamp; }
    }
}
