package me.qiooip.lazarus.modules.warps;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.modules.warps.api.WarpMessages;
import me.qiooip.lazarus.modules.warps.api.WarpStorage;
import me.qiooip.lazarus.modules.warps.api.WarpsApi;
import me.qiooip.lazarus.modules.warps.bukkit.WarpService;
import me.qiooip.lazarus.modules.warps.bukkit.command.DeleteWarpCommandHandler;
import me.qiooip.lazarus.modules.warps.bukkit.command.SetWarpCommandHandler;
import me.qiooip.lazarus.modules.warps.bukkit.command.WarpCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public final class WarpModule implements Module, WarpsApi {

    private final WarpService service;
    private final WarpMessages messages;
    private final WarpFormatter formatter;
    private final CommandRegistrar commandRegistrar;

    public WarpModule(
        WarpStorage storage,
        WarpMessages messages,
        WarpFormatter formatter,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new WarpService(storage, messages, formatter);
    }

    @Override
    public String name() {
        return "warps";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("warp", Collections.singletonList("warps"),
            new WarpCommandHandler(this, this.messages, this.formatter));
        this.commandRegistrar.register("setwarp", Collections.emptyList(),
            new SetWarpCommandHandler(this, this.messages, this.formatter));
        this.commandRegistrar.register("deletewarp", Collections.singletonList("delwarp"),
            new DeleteWarpCommandHandler(this, this.messages, this.formatter));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public Location getWarp(String name) {
        return this.service.getWarp(name);
    }

    @Override
    public boolean addWarp(String name, Location location) {
        return this.service.addWarp(name, location);
    }

    @Override
    public boolean deleteWarp(String name) {
        return this.service.deleteWarp(name);
    }

    @Override
    public void listWarps(CommandSender sender) {
        this.service.listWarps(sender);
    }

    @Override
    public Set<String> getWarpNames() {
        return this.service.getWarpNames();
    }
}
