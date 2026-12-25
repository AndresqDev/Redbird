package me.qiooip.lazarus.modules.deathsign.bukkit;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignClock;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignDateFormatter;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignItems;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class DeathSignService implements Listener {

    private final DeathSignSettings settings;
    private final DeathSignItems items;
    private final DeathSignClock clock;
    private final DeathSignDateFormatter dateFormatter;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public DeathSignService(
        DeathSignSettings settings,
        DeathSignItems items,
        DeathSignClock clock,
        DeathSignDateFormatter dateFormatter,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.items = Objects.requireNonNull(items, "items");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.dateFormatter = Objects.requireNonNull(dateFormatter, "dateFormatter");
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

    private boolean isDeathSign(Block block) {
        if(!(block.getState() instanceof Sign)) return false;

        Sign sign = (Sign) block.getState();
        String[] lines = sign.getLines();

        return lines.length > 0
            && lines[1] != null
            && lines[1].equals(this.settings.lore().get(1));
    }

    private ItemStack getDeathSign(Player player, Player killer) {
        String name = this.settings.name();
        List<String> lore = this.settings.lore().stream().map(line -> line
            .replace("<killer>", killer.getName())
            .replace("<victim>", player.getName())
            .replace("<date>", this.dateFormatter.format(this.clock.now())))
            .collect(Collectors.toList());

        return this.items.create(name, lore);
    }

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        if(!this.isDeathSign(event.getBlock())) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(!this.settings.enabled()) return;

        Player player = event.getEntity();
        Player killer = player.getKiller();

        if(killer != null && killer != player) {
            event.getDrops().add(this.getDeathSign(player, killer));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if(!this.isDeathSign(block)) return;

        event.setCancelled(true);

        Sign sign = (Sign) block.getState();

        block.getWorld().dropItemNaturally(block.getLocation(), this.items.create(
            this.settings.name(), Arrays.asList(sign.getLines())));

        block.setType(Material.AIR);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        ItemStack item = event.getItemInHand();

        if(!(block.getState() instanceof Sign)) return;
        if(!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
        if(!item.getItemMeta().getDisplayName().equals(this.settings.name())) return;

        Sign sign = (Sign) block.getState();

        List<String> lore = item.getItemMeta().getLore();

        IntStream.range(0, 4).forEach(i -> sign.setLine(i, lore.get(i)));

        sign.update();
        event.getPlayer().closeInventory();
    }
}
