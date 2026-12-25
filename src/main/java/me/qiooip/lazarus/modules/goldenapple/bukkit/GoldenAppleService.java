package me.qiooip.lazarus.modules.goldenapple.bukkit;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleFormatter;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessages;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleSettings;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;

import java.util.Objects;

public final class GoldenAppleService implements Listener {

    private final GoldenAppleSettings settings;
    private final GoldenAppleMessages messages;
    private final GoldenAppleFormatter formatter;
    private final GoldenAppleTimers timers;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public GoldenAppleService(
        GoldenAppleSettings settings,
        GoldenAppleMessages messages,
        GoldenAppleFormatter formatter,
        GoldenAppleTimers timers,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private void applyNormalCooldown(Player player) {
        int cooldown = this.settings.normalCooldownSeconds();
        if(cooldown == 0) return;

        this.timers.activateNormal(player);

        player.sendMessage(this.messages.prefix() + this.messages.message(
            GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_STARTED).replace("<time>",
            this.formatter.normalTime(this.settings.normalCooldownSeconds())));
    }

    private void applyEnchantedCooldown(Player player) {
        int cooldown = this.settings.enchantedCooldownSeconds();
        if(cooldown == 0) return;

        this.timers.activateEnchanted(player);

        player.sendMessage(this.messages.prefix() + this.messages.message(
            GoldenAppleMessage.ENCHANTED_APPLE_COOLDOWN_STARTED).replace("<time>",
            this.formatter.enchantedTime(this.settings.enchantedCooldownSeconds())));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if(event.getItem().getType() != Material.GOLDEN_APPLE) return;

        Player player = event.getPlayer();

        switch(event.getItem().getDurability()) {
            case 0: {
                if(this.timers.isNormalActive(player)) {
                    event.setCancelled(true);
                    player.sendMessage(this.messages.prefix() + this.messages.message(
                        GoldenAppleMessage.NORMAL_APPLE_COOLDOWN_DENY).replace("<time>",
                        this.timers.normalDynamicTimeLeft(player)));
                    player.updateInventory();
                    return;
                }

                this.applyNormalCooldown(player);
                break;
            }
            case 1: {
                if(this.timers.isEnchantedActive(player)) {
                    event.setCancelled(true);
                    player.sendMessage(this.messages.prefix() + this.messages.message(
                        GoldenAppleMessage.ENCHANTED_APPLE_COOLDOWN_DENY).replace("<time>",
                        this.timers.enchantedDynamicTimeLeft(player)));
                    player.updateInventory();
                    return;
                }

                this.applyEnchantedCooldown(player);
            }
        }
    }
}
