package me.qiooip.verification.mockbukkit;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ProbeListener implements Listener {

    private final ProbePlugin plugin;

    public ProbeListener(ProbePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onProbe(ProbeEvent event) {
        this.plugin.recordEvent(event.getPayload());
    }
}
