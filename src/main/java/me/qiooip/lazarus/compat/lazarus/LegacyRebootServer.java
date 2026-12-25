package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent.KickType;
import me.qiooip.lazarus.modules.reboot.api.RebootServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.spigotmc.SpigotConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class LegacyRebootServer implements RebootServer {

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }

    @Override
    public void kick(Player player, String reason) {
        LazarusKickEvent event = new LazarusKickEvent(player, KickType.REBOOT, reason);

        if(!event.isCancelled()) {
            player.kickPlayer(reason);
        }
    }

    @Override
    public void setupRestartScript() {
        File restartScript = new File(SpigotConfig.restartScript);

        Thread shutdownHook = new Thread(() -> {
            try {
                String os = System.getProperty("os.name").toLowerCase();

                if(os.contains("win")) {
                    Runtime.getRuntime().exec("cmd /c start " + restartScript.getPath());
                } else {
                    Runtime.getRuntime().exec(new String[] { "sh", restartScript.getPath() });
                }
            } catch(Exception e) {
                e.printStackTrace();
            }
        });

        shutdownHook.setDaemon(true);
        Runtime.getRuntime().addShutdownHook(shutdownHook);
    }

    @Override
    public void shutdown() {
        Bukkit.getServer().shutdown();
    }
}
