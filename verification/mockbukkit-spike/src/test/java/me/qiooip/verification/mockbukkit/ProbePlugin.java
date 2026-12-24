package me.qiooip.verification.mockbukkit;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.java.JavaPluginLoader;

import java.io.File;

public class ProbePlugin extends JavaPlugin {

    static final String PROBE_RESPONSE = "probe:ok";

    public ProbePlugin() {
    }

    protected ProbePlugin(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file) {
        super(loader, description, dataFolder, file);
    }

    private boolean loaded;
    private boolean enabled;
    private boolean disabled;
    private int ticks;
    private String lastEventPayload;

    @Override
    public void onLoad() {
        this.loaded = true;
    }

    @Override
    public void onEnable() {
        this.enabled = true;
        this.disabled = false;
        this.getCommand("probe").setExecutor(this);
        this.getServer().getPluginManager().registerEvents(new ProbeListener(this), this);
        this.getServer().getScheduler().runTaskTimer(this, () -> this.ticks++, 1L, 1L);
    }

    @Override
    public void onDisable() {
        this.enabled = false;
        this.disabled = true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(PROBE_RESPONSE);
        return true;
    }

    boolean wasLoaded() {
        return this.loaded;
    }

    boolean wasEnabled() {
        return this.enabled;
    }

    boolean wasDisabled() {
        return this.disabled;
    }

    int getTicks() {
        return this.ticks;
    }

    String getLastEventPayload() {
        return this.lastEventPayload;
    }

    void recordEvent(String payload) {
        this.lastEventPayload = payload;
    }
}
