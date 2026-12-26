package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.display.api.ScoreboardAbilities;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.abilities.GlobalAbilitiesTimer;
import org.bukkit.entity.Player;

import java.util.Map;

public final class LegacyDisplayScoreboardAbilities implements ScoreboardAbilities {

    @Override
    public boolean isGlobalCooldownActive(Player player) {
        return TimerManager.getInstance().getGlobalAbilitiesTimer().isActive(player);
    }

    @Override
    public String globalCooldownTimeLeft(Player player) {
        GlobalAbilitiesTimer timer = TimerManager.getInstance().getGlobalAbilitiesTimer();
        return timer.getTimeLeft(player);
    }

    @Override
    public Map<String, String> activeAbilities(Player player) {
        return TimerManager.getInstance().getAbilitiesTimer().getActiveAbilities(player);
    }
}
