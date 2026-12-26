package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpFaction;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import me.qiooip.lazarus.modules.pvp.classes.items.ClickableItem;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public abstract class PvpClass implements Listener {

    protected final PvpClassManagerService manager;
    protected final PvpPorts ports;
    private final String name;
    private final Material helmet;
    private final Material chestplate;
    private final Material leggings;
    private final Material boots;
    private final Set<UUID> players;
    private final List<PotionEffect> effects;
    private final Map<UUID, Integer> factionLimit;
    protected int warmup;

    protected PvpClass(PvpClassManagerService manager, PvpPorts ports, String name, Material helmet,
                       Material chestplate, Material leggings, Material boots) {
        this.manager = manager;
        this.ports = ports;
        this.name = name;
        this.helmet = helmet;
        this.chestplate = chestplate;
        this.leggings = leggings;
        this.boots = boots;
        this.players = new HashSet<>();
        this.effects = PvpClassUtils.loadPassiveEffects(this, "PASSIVE_EFFECTS", ports);
        this.factionLimit = new HashMap<>();
    }

    public void disable() {
        this.players.forEach(uuid -> this.deactivateClass(this.ports.players().getPlayer(uuid), true));
        this.players.clear();
        this.effects.clear();
        this.factionLimit.clear();
    }

    public String getName() {
        return this.name;
    }

    public String getDisplayName() {
        return this.name;
    }

    public Material getHelmet() { return this.helmet; }
    public Material getChestplate() { return this.chestplate; }
    public Material getLeggings() { return this.leggings; }
    public Material getBoots() { return this.boots; }
    public Set<UUID> getPlayers() { return this.players; }
    public List<PotionEffect> getEffects() { return this.effects; }
    public Map<UUID, Integer> getFactionLimit() { return this.factionLimit; }
    public int getWarmup() { return this.warmup; }
    public void setWarmup(int warmup) { this.warmup = warmup; }
    public PvpClassManagerService getManager() { return this.manager; }

    public void activateClass(UUID uuid) {
        Player player = this.ports.players().getPlayer(uuid);
        if(player == null || !this.isWearingFull(player)) return;
        if(this.ports.events().firePvpClassEquip(player, this)) return;

        this.players.add(uuid);
        for(PotionEffect effect : this.effects) {
            this.ports.nms().addPotionEffect(player, effect);
        }

        player.sendMessage(this.ports.messages().text("PVP_CLASSES.ACTIVATED")
            .replace("<name>", this.getDisplayName()));

        if(this instanceof Miner) {
            Miner miner = (Miner) this;
            int diamondsMined = player.getStatistic(Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
            for(Miner.DiamondData data : miner.getDiamondData(diamondsMined)) {
                for(PotionEffect effect : data.getEffects()) {
                    this.ports.nms().addPotionEffect(player, effect);
                }
            }
        }
    }

    void deactivateClass(Player player, boolean disable) {
        if(!disable) {
            this.players.remove(player.getUniqueId());
        }

        for(PotionEffect effect : this.effects) {
            this.ports.nms().removeInfinitePotionEffect(player, effect);
        }

        if(this instanceof Miner) {
            Miner miner = (Miner) this;
            int diamondsMined = player.getStatistic(Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
            for(Miner.DiamondData data : miner.getDiamondData(diamondsMined)) {
                for(PotionEffect effect : data.getEffects()) {
                    this.ports.nms().removeInfinitePotionEffect(player, effect);
                }
            }
        }

        this.ports.events().firePvpClassUnequip(player, this);
    }

    protected void applyClickableEffect(Player player, ClickableItem clickable, boolean archer) {
        String effect = AbilityText.effectName(clickable.getPotionEffect());
        this.manager.addPotionEffect(player, clickable.getPotionEffect());
        this.ports.items().removeOneItem(player);

        String message = archer ? this.ports.messages().text("ARCHER_CLASS.CLICKABLE_ACTIVATED")
            : this.ports.messages().text("ROGUE_CLASS.CLICKABLE_ACTIVATED");
        player.sendMessage(this.ports.messages().text("PREFIX") + message
            .replace("<effect>", effect)
            .replace("<seconds>", String.valueOf(clickable.getPotionEffect().getDuration() / 20)));
    }

    public boolean isActive(Player player) {
        return this.players.contains(player.getUniqueId());
    }

    boolean isWarmupOrActive(Player player) {
        return this.ports.timers().isWarmupActive(player, this.name) || this.isActive(player);
    }

    private boolean isWearingFull(Player player) {
        for(ItemStack armor : player.getInventory().getArmorContents()) {
            if(armor == null) return false;
        }

        ItemStack[] armor = player.getInventory().getArmorContents();
        return armor[3].getType() == this.helmet && armor[2].getType() == this.chestplate
            && armor[1].getType() == this.leggings && armor[0].getType() == this.boots;
    }

    boolean isAtFactionLimit(PvpFaction faction) {
        Integer limit = this.ports.settings().factionPvpClassLimit(this.name);
        return limit != null && limit != -1
            && this.factionLimit.getOrDefault(faction.id(), -1) >= limit;
    }

    public void checkEquipmentChange(Player player) {
        if(this.isWearingFull(player)) {
            if(this.isWarmupOrActive(player)) return;

            if(this.warmup <= 0) {
                this.activateClass(player.getUniqueId());
                return;
            }

            this.ports.timers().activateWarmup(player, this.warmup, this.name, this::activateClass);
            player.sendMessage(this.ports.messages().text("PVP_CLASSES.WARMING_UP")
                .replace("<name>", this.getDisplayName()));
            return;
        }

        if(this.ports.timers().isWarmupActive(player, this.name)) {
            this.ports.timers().cancelWarmup(player, this.name);
            player.sendMessage(this.ports.messages().text("PVP_CLASSES.WARMUP_CANCELLED")
                .replace("<name>", this.getDisplayName()));
            return;
        }

        if(this.isActive(player)) {
            this.deactivateClass(player, false);
            player.sendMessage(this.ports.messages().text("PVP_CLASSES.DEACTIVATED")
                .replace("<name>", this.getDisplayName()));
        }
    }

    public final void applyScoreboardLines(Player player, PvpScoreboard scoreboard) {
        if(this.isActive(player)) {
            this.applyActiveScoreboardLines(player, scoreboard);
            return;
        }

        if(this.ports.timers().isWarmupActive(player, this.name)) {
            scoreboard.addLine(ChatColor.BLUE);
            scoreboard.add(this.ports.timers().warmupPlaceholder(),
                this.ports.timers().warmupScoreboardEntry(player, this.name));
        }
    }

    public void applyActiveScoreboardLines(Player player, PvpScoreboard scoreboard) {
        scoreboard.addLine(ChatColor.BLUE);
        scoreboard.add(this.ports.settings().pvpClassActivePlaceholder(), this.getDisplayName());
    }
}
