package me.qiooip.lazarus.modules.stattrak.bukkit;

import me.qiooip.lazarus.modules.stattrak.api.StattrakClock;
import me.qiooip.lazarus.modules.stattrak.api.StattrakDateFormatter;
import me.qiooip.lazarus.modules.stattrak.api.StattrakSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StattrakService implements Listener {

    private final StattrakSettings settings;
    private final StattrakClock clock;
    private final StattrakDateFormatter dateFormatter;
    private final ListenerRegistrar listenerRegistrar;
    private final Pattern pattern;
    private boolean listenerRegistered;

    public StattrakService(
        StattrakSettings settings,
        StattrakClock clock,
        StattrakDateFormatter dateFormatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.dateFormatter = Objects.requireNonNull(dateFormatter, "dateFormatter");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.pattern = Pattern.compile("\\d+");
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

    private void setNewStattrakItem(Player player, Player killer, ItemStack item) {
        ItemMeta meta = item.getItemMeta();

        meta.setLore(Arrays.asList("", this.settings.killsFormat()
            .replace("<kills>", String.valueOf(1)), "", this.getKillLine(player, killer)));

        item.setItemMeta(meta);
    }

    private String getKillLine(Player player, Player killer) {
        return this.settings.killString()
            .replace("<player>", player.getName())
            .replace("<killer>", killer.getName())
            .replace("<date>", this.dateFormatter.format(this.clock.now()));
    }

    private int getKillCount(ItemStack item) {
        String kills = this.settings.killsFormat().replace("<kills>", "");

        String line = item.getItemMeta().getLore().stream()
            .filter(lore -> lore.startsWith(kills)).findFirst().orElse("");
        Matcher matcher = this.pattern.matcher(ChatColor.stripColor(line));

        return matcher.find() ? Integer.parseInt(matcher.group()) : 0;
    }

    private boolean hasStattrak(ItemStack item) {
        return this.getKillCount(item) != 0;
    }

    private void updateStattrakLore(Player player, Player killer, ItemStack item) {
        if(!this.settings.enabled() || !this.settings.trackingItems().contains(item.getType().name())) return;

        if(!item.getItemMeta().hasLore() || !this.hasStattrak(item)) {
            this.setNewStattrakItem(player, killer, item);
            return;
        }

        ItemMeta itemMeta = item.getItemMeta();
        int index = itemMeta.getLore().indexOf(this.settings.killsFormat()
            .replace("<kills>", String.valueOf(this.getKillCount(item))));

        List<String> lore = itemMeta.getLore();

        switch(itemMeta.getLore().size() - (index + 1)) {
            case 2: {
                lore.set(index, this.settings.killsFormat()
                    .replace("<kills>", String.valueOf(this.getKillCount(item) + 1)));
                lore.add(lore.size() - 1, this.getKillLine(player, killer));
                break;
            }
            case 3: {
                lore.set(index, this.settings.killsFormat()
                    .replace("<kills>", String.valueOf(this.getKillCount(item) + 1)));
                lore.add(lore.size() - 2, this.getKillLine(player, killer));
                break;
            }
            case 4: {
                lore.set(index, this.settings.killsFormat()
                    .replace("<kills>", String.valueOf(this.getKillCount(item) + 1)));
                lore.add(lore.size() - 3, this.getKillLine(player, killer));
                lore.remove(lore.size() - 1);
            }
        }

        itemMeta.setLore(lore);
        item.setItemMeta(itemMeta);
    }

    @EventHandler
    public void onPlayerDeathEvent(PlayerDeathEvent event) {
        Player player = event.getEntity();

        Player killer = player.getKiller();
        if(killer == null || player == killer) return;

        ItemStack item = killer.getItemInHand();
        if(item == null || item.getType() == Material.AIR) return;

        this.updateStattrakLore(player, killer, item);
    }
}
