package me.qiooip.lazarus.modules.pvp.classes;

import me.qiooip.lazarus.modules.pvp.abilities.AbilityText;
import me.qiooip.lazarus.modules.pvp.api.PvpPorts;
import me.qiooip.lazarus.modules.pvp.api.PvpScoreboard;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public class Miner extends PvpClass {

    private final Map<Integer, DiamondData> diamondData;

    public Miner(PvpClassManagerService manager, PvpPorts ports) {
        super(manager, ports, "Miner", Material.IRON_HELMET, Material.IRON_CHESTPLATE,
            Material.IRON_LEGGINGS, Material.IRON_BOOTS);
        this.warmup = ports.settings().minerWarmup();
        this.diamondData = new HashMap<>();
        this.loadDiamondData();
    }

    @Override
    public String getDisplayName() {
        return this.ports.settings().kitmapModeEnabled() ? "Builder" : "Miner";
    }

    private void loadDiamondData() {
        ConfigurationSection section = this.ports.config().classes()
            .getConfigurationSection("MINER_CLASS.POTION_EFFECT_REWARDS");

        section.getKeys(false).forEach(diamondAmount -> {
            int diamonds = Integer.parseInt(diamondAmount);
            String name = section.getString(diamondAmount + ".NAME");
            List<PotionEffect> effects = PvpClassUtils.loadPassiveEffects(this,
                "POTION_EFFECT_REWARDS." + diamondAmount + ".EFFECTS", this.ports);
            this.diamondData.put(diamonds, new DiamondData(name, diamonds, effects));
        });
    }

    public Collection<DiamondData> getDiamondData(int diamondAmount) {
        return this.diamondData.values().stream().filter(data -> data.getDiamonds() <= diamondAmount)
            .collect(Collectors.toList());
    }

    public void sendEffectInfo(CommandSender sender) {
        sender.sendMessage(this.ports.messages().text("MINER_EFFECT_COMMAND.HEADER"));
        sender.sendMessage(this.ports.messages().text("MINER_EFFECT_COMMAND.TITLE"));

        this.diamondData.values().stream().sorted(Comparator.comparingInt(DiamondData::getDiamonds))
            .forEach(data -> {
                StringJoiner joiner = new StringJoiner(", ");
                data.getEffects().forEach(effect -> joiner.add(AbilityText.effectName(effect)));

                for(String line : this.ports.messages().lines("MINER_EFFECT_COMMAND.FORMAT")) {
                    sender.sendMessage(line
                        .replace("<name>", data.getName())
                        .replace("<diamonds>", String.valueOf(data.getDiamonds()))
                        .replace("<effects>", joiner.toString()));
                }
            });

        sender.sendMessage(this.ports.messages().text("MINER_EFFECT_COMMAND.FOOTER"));
    }

    @Override
    public void applyActiveScoreboardLines(Player player, PvpScoreboard scoreboard) {
        super.applyActiveScoreboardLines(player, scoreboard);

        if(!this.ports.settings().kitmapModeEnabled()) {
            int minedDiamonds = player.getStatistic(Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
            scoreboard.add(this.ports.settings().minerDiamondCountPlaceholder(), minedDiamonds + "");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if(block.getType() != Material.DIAMOND_ORE || event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        Player player = event.getPlayer();
        int diamonds = player.getStatistic(Statistic.MINE_BLOCK, Material.DIAMOND_ORE) + 1;
        DiamondData diamondData = this.diamondData.get(diamonds);
        if(diamondData == null) return;

        diamondData.getEffects().forEach(effect -> this.manager.addPotionEffect(player, effect));
        this.ports.server().broadcast(this.ports.messages().text("MINER_CLASS.EFFECT_REWARD")
            .replace("<player>", player.getName()).replace("<name>", diamondData.getName()));
    }

    public static class DiamondData {

        private final String name;
        private final int diamonds;
        private final List<PotionEffect> effects;

        public DiamondData(String name, int diamonds, List<PotionEffect> effects) {
            this.name = name;
            this.diamonds = diamonds;
            this.effects = effects;
        }

        public String getName() { return this.name; }
        public int getDiamonds() { return this.diamonds; }
        public List<PotionEffect> getEffects() { return this.effects; }
    }
}
