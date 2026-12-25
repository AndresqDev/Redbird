package me.qiooip.lazarus.modules.crowbar.bukkit;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarApi;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarClaims;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarItems;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessages;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class CrowbarService implements CrowbarApi, Listener {

    private final CrowbarSettings settings;
    private final CrowbarItems items;
    private final CrowbarMessages messages;
    private final CrowbarClaims claims;
    private final ListenerRegistrar listenerRegistrar;
    private final Pattern pattern;
    private boolean listenerRegistered;

    public CrowbarService(
        CrowbarSettings settings,
        CrowbarItems items,
        CrowbarMessages messages,
        CrowbarClaims claims,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.items = Objects.requireNonNull(items, "items");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.claims = Objects.requireNonNull(claims, "claims");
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

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() != Action.LEFT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if(!event.hasItem() || !this.isCrowbar(event.getItem())) return;

        Block block = event.getClickedBlock();

        if(block.getType() != Material.MOB_SPAWNER && block.getType() != Material.ENDER_PORTAL_FRAME) {
            if(block.getType() == Material.GRASS || block.getType() == Material.DIRT) {
                event.setCancelled(true);
            }

            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();

        if(block.getWorld().getEnvironment() == World.Environment.NETHER) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.CROWBAR_DENY_USAGE_NETHER));
            return;
        }

        if(block.getWorld().getEnvironment() == World.Environment.THE_END) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.CROWBAR_DENY_USAGE_END));
            return;
        }

        Location location = block.getLocation();

        if(this.settings.disableInWarzone() && this.claims.isWarzone(location)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.CROWBAR_DENY_USAGE_WARZONE));
            return;
        }

        if(this.claims.isSystemClaim(location)) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.message(
                CrowbarMessage.FACTIONS_PROTECTION_DENY_INTERACT)
                .replace("<faction>", this.claims.displayName(player, location)));
            return;
        }

        if(this.claims.isProtectedOtherFaction(player, location)) {
            player.sendMessage(this.messages.factionPrefix() + this.messages.message(
                CrowbarMessage.FACTIONS_PROTECTION_DENY_INTERACT)
                .replace("<faction>", this.claims.displayName(player, location)));
            return;
        }

        switch(block.getType()) {
            case MOB_SPAWNER: {
                this.handleSpawnerBreak(player, event.getItem(), block);
                break;
            }
            case ENDER_PORTAL_FRAME: {
                this.handlePortalFrameBreak(player, event.getItem(), block);
                break;
            }
        }
    }

    private void handleSpawnerBreak(Player player, ItemStack item, Block block) {
        int spawnerUses = this.getUses(item, 0);

        if(spawnerUses <= 0) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.CROWBAR_ZERO_USAGES_SPAWNERS));
            return;
        }

        CreatureSpawner creatureSpawner = (CreatureSpawner) block.getState();
        EntityType entityType = creatureSpawner.getSpawnedType();

        String name = this.settings.spawnerNameColor() + entityType.name() + " Spawner";
        ItemStack spawner = this.items.createSpawner(entityType, name);

        block.setType(Material.AIR);
        block.getWorld().playEffect(block.getLocation(), Effect.STEP_SOUND, Material.MOB_SPAWNER.getId());
        block.getWorld().dropItemNaturally(block.getLocation(), spawner);

        int portalUses = this.getUses(item, 1);

        if(--spawnerUses <= 0 && portalUses <= 0) {
            player.setItemInHand(new ItemStack(Material.AIR));
            return;
        }

        this.updateCrowbarMeta(item, spawnerUses, portalUses);
    }

    private void handlePortalFrameBreak(Player player, ItemStack item, Block block) {
        int portalUses = this.getUses(item, 1);

        if(portalUses <= 0) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                CrowbarMessage.CROWBAR_ZERO_USAGES_PORTALS));
            return;
        }

        block.setType(Material.AIR);
        block.getWorld().playEffect(block.getLocation(), Effect.STEP_SOUND, Material.ENDER_PORTAL_FRAME.getId());
        block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.ENDER_PORTAL_FRAME));

        int spawnerUses = this.getUses(item, 0);

        if(--portalUses <= 0 && spawnerUses <= 0) {
            player.setItemInHand(new ItemStack(Material.AIR));
            return;
        }

        this.updateCrowbarMeta(item, spawnerUses, portalUses);
    }

    private boolean isCrowbar(ItemStack item) {
        return (item != null) && (item.getType() == this.settings.item().getType()) && (item.getItemMeta()
            .hasDisplayName()) && (item.getItemMeta().getDisplayName().equals(this.settings.name()));
    }

    private int getUses(ItemStack item, int index) {
        int uses = 0;

        Matcher matcher = this.pattern.matcher(ChatColor.stripColor(item.getItemMeta()
            .getLore().get(index)));
        while(matcher.find()) {
            uses = Integer.parseInt(matcher.group());
        }

        return uses;
    }

    @Override
    public ItemStack getNewCrowbar() {
        ItemStack crowbar = this.settings.item().clone();
        this.updateCrowbarMeta(crowbar, this.settings.spawnerUses(), this.settings.portalUses());

        return crowbar;
    }

    private void updateCrowbarMeta(ItemStack item, int spawners, int portals) {
        List<String> lore = this.settings.lore().stream().map(line -> line
            .replace("<scount>", String.valueOf(spawners))
            .replace("<pcount>", String.valueOf(portals)))
            .collect(Collectors.toList());

        this.items.applyMeta(item, this.settings.name(), lore);
    }
}
