package me.qiooip.lazarus.modules.conquest.bukkit;

import me.qiooip.lazarus.games.conquest.event.ConquestCappedEvent;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;
import me.qiooip.lazarus.modules.conquest.api.ConquestSigns;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.IntStream;

public final class ConquestEventListener implements Listener {

    private final ConquestFactions factions;
    private final ConquestSettings settings;
    private final ConquestSigns signs;

    public ConquestEventListener(ConquestFactions factions, ConquestSettings settings, ConquestSigns signs) {
        this.factions = Objects.requireNonNull(factions, "factions");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.signs = Objects.requireNonNull(signs, "signs");
    }

    private boolean isConquestSign(Block block) {
        if(block.getType() != Material.WALL_SIGN && block.getType() != Material.SIGN_POST) return false;

        Sign sign = (Sign) block.getState();
        String[] lines = sign.getLines();
        return lines.length > 0 && lines[1] != null && lines[1].equals(this.settings.cappedSignLore().get(1));
    }

    @EventHandler
    public void onConquestCapped(ConquestCappedEvent event) {
        Player capper = event.getCapper();
        event.getLoot().handleRewards(capper);

        String factionName = this.factions.rewardCapper(capper, this.settings.factionTopConquestCap());

        if(!this.settings.cappedSignEnabled()) return;

        if(capper.getInventory().firstEmpty() == -1) {
            capper.getWorld().dropItemNaturally(capper.getLocation(), this.signs.createCapSign(capper, factionName));
        } else {
            capper.getInventory().addItem(this.signs.createCapSign(capper, factionName));
        }
    }

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        if(!this.isConquestSign(event.getBlock())) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.isConquestSign(event.getBlock())) return;

        event.setCancelled(true);

        Block block = event.getBlock();
        Sign sign = (Sign) block.getState();

        block.getWorld().dropItemNaturally(block.getLocation(),
            this.signs.createSignItem(Arrays.asList(sign.getLines())));
        block.setType(Material.AIR);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        if(block.getType() != Material.WALL_SIGN && block.getType() != Material.SIGN_POST) return;

        ItemStack item = event.getPlayer().getItemInHand();
        if(!item.hasItemMeta() || !item.getItemMeta().hasDisplayName() || !item.getItemMeta().hasLore()) return;
        if(!item.getItemMeta().getDisplayName().equalsIgnoreCase(this.settings.cappedSignName())) return;

        Sign sign = (Sign) block.getState();

        IntStream.range(0, 4).forEach(i -> sign.setLine(i, item.getItemMeta().getLore().get(i)));

        sign.update();
        event.getPlayer().closeInventory();
    }
}
