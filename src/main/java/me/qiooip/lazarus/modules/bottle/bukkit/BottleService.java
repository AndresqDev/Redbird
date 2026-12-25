package me.qiooip.lazarus.modules.bottle.bukkit;

import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.bottle.api.BottleItems;
import me.qiooip.lazarus.modules.bottle.api.BottleMessages;
import me.qiooip.lazarus.modules.bottle.api.BottleSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class BottleService implements BottleApi, Listener {

    private final BottleSettings settings;
    private final BottleMessages messages;
    private final BottleItems items;
    private final ListenerRegistrar listenerRegistrar;
    private final Pattern pattern = Pattern.compile("\\d+");
    private boolean listenerRegistered;

    public BottleService(
        BottleSettings settings,
        BottleMessages messages,
        BottleItems items,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.items = Objects.requireNonNull(items, "items");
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

    @Override
    public ItemStack getBottle(Player player, int level) {
        if(player.getLevel() == 0 || player.getLevel() < level) return null;

        List<String> lore = this.settings.lore().stream()
            .map(line -> line.replace("<exp>", String.valueOf(level)))
            .collect(Collectors.toList());

        return this.items.createBottle(this.settings.name(), lore);
    }

    private int getExpLevel(List<String> lore) {
        AtomicInteger exp = new AtomicInteger();

        lore.forEach(line -> {
            Matcher matcher = this.pattern.matcher(ChatColor.stripColor(line));
            while(matcher.find()) {
                exp.set(Integer.parseInt(matcher.group()));
            }
        });

        return exp.get();
    }

    private boolean isExpBottle(ItemStack item) {
        return (item != null) && (item.getType().equals(Material.EXP_BOTTLE))
            && (item.getItemMeta().hasDisplayName())
            && (item.getItemMeta().getDisplayName().equals(this.settings.name()));
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(!this.settings.dropOnDeath()) return;

        Player player = event.getEntity();

        if(this.getBottle(player, player.getLevel()) == null) return;

        player.getWorld().dropItemNaturally(player.getLocation(), this.getBottle(player, player.getLevel()));
        player.setLevel(0);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if(!this.isExpBottle(player.getItemInHand())) return;

        int expLevel = this.getExpLevel(player.getItemInHand().getItemMeta().getLore());

        event.setCancelled(true);

        this.items.removeOneItem(player);
        player.giveExpLevels(expLevel);
    }
}
