package me.qiooip.lazarus.modules.eotw.support;

import me.qiooip.lazarus.modules.eotw.api.EotwTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class FakeEotwTimers implements EotwTimers {

    public boolean eotwTimerActive;
    public final List<Activation> activations = new ArrayList<>();
    public int cancelEotwTimerCalls;
    public final Set<Player> activePvp = new LinkedHashSet<>();
    public final List<Player> cancelledPvp = new ArrayList<>();
    public int cancelDtrRegenCalls;
    public int startDtrRegenCalls;

    @Override
    public boolean isEotwTimerActive() {
        return this.eotwTimerActive;
    }

    @Override
    public void activateEotwTimer(CommandSender sender, int delay) {
        this.activations.add(new Activation(sender, delay));
    }

    @Override
    public void cancelEotwTimer() {
        this.cancelEotwTimerCalls++;
        this.eotwTimerActive = false;
    }

    @Override
    public boolean isPvpProtectionActive(Player player) {
        return this.activePvp.contains(player);
    }

    @Override
    public void cancelPvpProtection(Player player) {
        this.cancelledPvp.add(player);
        this.activePvp.remove(player);
    }

    @Override
    public void cancelDtrRegen() {
        this.cancelDtrRegenCalls++;
    }

    @Override
    public void startDtrRegen() {
        this.startDtrRegenCalls++;
    }

    public static final class Activation {

        public final CommandSender sender;
        public final int delay;

        private Activation(CommandSender sender, int delay) {
            this.sender = sender;
            this.delay = delay;
        }
    }
}
