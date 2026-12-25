package me.qiooip.lazarus.modules.expamplifier.bukkit;

import me.qiooip.lazarus.modules.expamplifier.api.ExpAmplifierSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class ExpAmplifierService implements Listener {

    private final ExpAmplifierSettings settings;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public ExpAmplifierService(
        ExpAmplifierSettings settings,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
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

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if(event.getEntity().getKiller() == null) return;

        Player player = event.getEntity().getKiller();

        ItemStack item = player.getItemInHand();
        if(item == null || !item.containsEnchantment(Enchantment.LOOT_BONUS_MOBS)) return;

        int amplifier = item.getEnchantmentLevel(Enchantment.LOOT_BONUS_MOBS)
            * this.settings.lootingMultiplier();

        event.setDroppedExp(event.getDroppedExp() * amplifier);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        ItemStack item = event.getPlayer().getItemInHand();
        if(item == null || !item.containsEnchantment(Enchantment.LOOT_BONUS_BLOCKS)) return;

        int amplifier = item.getEnchantmentLevel(Enchantment.LOOT_BONUS_BLOCKS)
            * this.settings.fortuneMultiplier();

        event.setExpToDrop(event.getExpToDrop() * amplifier);
    }
}
