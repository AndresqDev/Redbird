package me.qiooip.lazarus.modules.potionlimiter.bukkit;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimit;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterApi;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterMessages;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterPotions;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterScheduler;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimits;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class PotionLimiterService implements PotionLimiterApi, Listener {

    private final List<PotionLimit> limits;
    private final PotionLimiterMessages messages;
    private final PotionLimiterPotions potions;
    private final PotionLimiterScheduler scheduler;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public PotionLimiterService(
        PotionLimits limits,
        PotionLimiterMessages messages,
        PotionLimiterPotions potions,
        PotionLimiterScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.potions = Objects.requireNonNull(potions, "potions");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.limits = new ArrayList<>(Objects.requireNonNull(limits, "limits").load());
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.limits.clear();
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private PotionLimit getPotionLimit(PotionEffectType type) {
        return this.limits.stream().filter(limit -> limit.type() == type).findFirst().orElse(null);
    }

    @Override
    public boolean shouldNotCancelEffect(org.bukkit.potion.Potion potion) {
        if(potion == null) return true;

        for(PotionEffect effect : potion.getEffects()) {
            PotionLimit limit = this.getPotionLimit(effect.getType());
            if(limit == null) return true;

            if(limit.level() == 0 || (effect.getAmplifier() + 1) > limit.level()) return false;
            if(potion.hasExtendedDuration() && !limit.extended()) return false;
        }

        return true;
    }

    @Override
    public boolean shouldNotCancelEffect(org.bukkit.potion.PotionEffect effect) {
        PotionLimit limit = this.getPotionLimit(effect.getType());
        if(limit == null) return true;

        return limit.level() != 0 && (effect.getAmplifier() + 1) <= limit.level();
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionBrew(BrewEvent event) {
        BrewerInventory brewer = event.getContents();
        ItemStack ingredient = brewer.getIngredient().clone();

        ItemStack[] potions = new ItemStack[3];

        for(int i = 0; i < 3; i++) {
            if(event.getContents().getItem(i) == null) continue;

            potions[i] = brewer.getItem(i).clone();
        }

        this.scheduler.runSync(() -> {
            for(int i = 0; i < 3; i++) {
                if(brewer.getItem(i) == null || brewer.getItem(i).getDurability() == 0) continue;
                if(this.shouldNotCancelEffect(this.potions.fromItemStack(brewer.getItem(i)))) continue;

                brewer.setItem(i, potions[i]);
            }
        });
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();

        if(item.getType() != Material.POTION || item.getDurability() == 0) return;
        if(this.shouldNotCancelEffect(this.potions.fromItemStack(item))) return;

        event.setCancelled(true);

        Player player = event.getPlayer();

        player.setItemInHand(new ItemStack(Material.AIR));
        player.sendMessage(this.messages.denyMessage());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotionSplash(PotionSplashEvent event) {
        ThrownPotion thrownPotion = event.getPotion();
        if(this.shouldNotCancelEffect(this.potions.fromItemStack(thrownPotion.getItem()))) return;

        event.setCancelled(true);

        if(!(thrownPotion.getShooter() instanceof Player)) return;
        Player player = (Player) thrownPotion.getShooter();

        player.setItemInHand(new ItemStack(Material.AIR));
        player.sendMessage(this.messages.denyMessage());
    }
}
