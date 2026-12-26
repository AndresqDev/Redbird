package me.qiooip.lazarus.modules.enchantlimiter.bukkit;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterItems;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterMessages;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRule;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRules;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class EnchantLimiterService implements Listener {

    private final EnchantLimiterSettings settings;
    private final EnchantLimiterMessages messages;
    private final EnchantLimiterItems items;
    private final ListenerRegistrar listenerRegistrar;
    private final List<EnchantLimit> enchantLimits;
    private boolean listenerRegistered;

    public EnchantLimiterService(
        EnchantLimiterRules rules,
        EnchantLimiterSettings settings,
        EnchantLimiterMessages messages,
        EnchantLimiterItems items,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.items = Objects.requireNonNull(items, "items");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.enchantLimits = new ArrayList<>();

        for(EnchantLimiterRule rule : Objects.requireNonNull(rules, "rules").load()) {
            this.enchantLimits.add(new EnchantLimit(
                Enchantment.getByName(rule.enchantmentName()), rule.level()));
        }
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.enchantLimits.clear();
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private EnchantLimit getEnchantLimit(Enchantment enchantment) {
        for(EnchantLimit limit : this.enchantLimits) {
            if(limit.enchantment.equals(enchantment)) {
                return limit;
            }
        }
        return null;
    }

    private void updateEnchantments(Player player, ItemStack item) {
        item.getEnchantments().keySet().forEach(enchantment -> {
            EnchantLimit limit = this.getEnchantLimit(enchantment);
            if(limit == null || item.getEnchantmentLevel(enchantment) <= limit.level) return;

            item.removeEnchantment(limit.enchantment);

            if(limit.level > 0) {
                try {
                    item.addEnchantment(limit.enchantment, limit.level);
                } catch(IllegalArgumentException ignored) {
                }
            }
        });

        if(player != null) {
            this.items.updateInventory(player);
        }
    }

    private void updateEnchantmentBook(Player player, ItemStack book) {
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();

        meta.getStoredEnchants().keySet().forEach(enchantment -> {
            EnchantLimit limit = this.getEnchantLimit(enchantment);
            if(limit == null || meta.getStoredEnchantLevel(enchantment) <= limit.level) return;

            meta.removeStoredEnchant(limit.enchantment);

            if(limit.level > 0) {
                try {
                    meta.addStoredEnchant(limit.enchantment, limit.level, false);
                } catch(IllegalArgumentException ignored) {
                }
            }
        });

        book.setItemMeta(meta);
        this.items.updateInventory(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEnchantItem(EnchantItemEvent event) {
        Map<Enchantment, Integer> toAdd = event.getEnchantsToAdd();

        this.enchantLimits.forEach(limit -> {
            if(!toAdd.containsKey(limit.enchantment)) return;
            if(toAdd.get(limit.enchantment) <= limit.level) return;

            toAdd.remove(limit.enchantment);
            if(limit.level < 1) return;

            toAdd.put(limit.enchantment, limit.level);
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(event.getClickedInventory() == null
            || event.getClickedInventory().getType() != InventoryType.ANVIL) return;
        if(event.getSlotType() != SlotType.RESULT) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCurrentItem();

        if(item.hasItemMeta() && item.getItemMeta() instanceof EnchantmentStorageMeta) {
            this.updateEnchantmentBook(player, item);
            return;
        }

        if(item.hasItemMeta() && item.getItemMeta().hasLore()) {
            if(!item.getItemMeta().getLore().contains(this.settings.unrepairableLore())) {
                this.updateEnchantments(player, item);
                return;
            }

            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + this.messages.unrepairableItemMessage());
            return;
        }

        this.updateEnchantments(player, item);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if(!(event.getCaught() instanceof ItemStack)) return;

        ItemStack item = (ItemStack) event.getCaught();
        if(item.getEnchantments() == null || item.getEnchantments().isEmpty()) return;

        this.updateEnchantments(null, item);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if(event.getEntity() instanceof Player) return;

        event.getDrops().forEach(item -> {
            if(item == null || item.getType() == Material.AIR) return;
            if(item.getEnchantments() == null || item.getEnchantments().isEmpty()) return;

            this.updateEnchantments(null, item);
        });
    }

    private static final class EnchantLimit {

        private final Enchantment enchantment;
        private final int level;

        private EnchantLimit(Enchantment enchantment, int level) {
            this.enchantment = enchantment;
            this.level = level;
        }
    }
}
