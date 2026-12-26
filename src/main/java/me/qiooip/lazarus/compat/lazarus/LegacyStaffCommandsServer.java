package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LegacyStaffCommandsServer implements StaffServer {

    @Override
    public Player getPlayer(String name) {
        return Bukkit.getPlayer(name);
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }

    @Override
    public double currentTps() {
        return Bukkit.spigot().getTPS()[0];
    }

    @Override
    public List<World> worlds() {
        return Bukkit.getWorlds();
    }

    @Override
    public int viewDistance() {
        return Bukkit.getViewDistance();
    }

    @Override
    public void changeServerSlots(int amount) {
        NmsUtils.getInstance().changeServerSlots(amount);
    }

    @Override
    public void setServerViewDistance(int amount) {
        NmsUtils.getInstance().setViewDistance(amount);
    }

    @Override
    public void setPlayerViewDistance(Player player, int amount) {
        player.spigot().setViewDistance(amount);
    }
}
