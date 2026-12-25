package me.qiooip.lazarus.modules.warps.bukkit;

import me.qiooip.lazarus.modules.warps.api.WarpEntry;
import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessage;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpStorage;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeMap;

public final class WarpService implements WarpsApi {

    private final WarpStorage storage;
    private final WarpMessages messages;
    private final WarpFormatter formatter;
    private final Map<String, Location> warps;

    private boolean started;

    public WarpService(WarpStorage storage, WarpMessages messages, WarpFormatter formatter) {
        this.storage = Objects.requireNonNull(storage, "storage");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.warps = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    }

    public void start() {
        for(WarpEntry entry : this.storage.load()) {
            this.addWarp(entry.getName(), entry.getLocation());
        }
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started) {
                this.storage.save(this.warps);
            }
        } finally {
            this.warps.clear();
            this.started = false;
        }
    }

    @Override
    public Location getWarp(String name) {
        return this.warps.get(name);
    }

    @Override
    public boolean addWarp(String name, Location location) {
        if(this.warps.containsKey(name)) return false;

        this.warps.put(name, location);
        return true;
    }

    @Override
    public boolean deleteWarp(String name) {
        if(!this.warps.containsKey(name)) return false;

        this.warps.remove(name);
        return true;
    }

    @Override
    public void listWarps(CommandSender sender) {
        StringJoiner joiner = new StringJoiner(", ");
        this.warps.keySet().forEach(warp -> joiner.add(this.formatter.capitalize(warp.toLowerCase())));

        sender.sendMessage(this.messages.message(WarpMessage.WARP_LIST).replace("<warps>", joiner.toString()));
    }

    @Override
    public Set<String> getWarpNames() {
        return this.warps.keySet();
    }
}
