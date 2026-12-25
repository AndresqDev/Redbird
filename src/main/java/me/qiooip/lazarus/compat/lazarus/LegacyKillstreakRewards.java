package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakRewards;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LegacyKillstreakRewards implements KillstreakRewards {

    @Override
    public Map<Integer, List<String>> load() {
        ConfigurationSection section = Lazarus.getInstance().getConfig()
            .getSection("KITMAP_KILLSTREAK.KILLS");
        Map<Integer, List<String>> rewards = new HashMap<>();

        section.getKeys(false).forEach(killCount -> {
            int amount;
            try {
                amount = Integer.parseInt(killCount);
            } catch(NumberFormatException error) {
                return;
            }

            rewards.put(amount, section.getStringList(killCount));
        });

        return rewards;
    }
}
