package me.qiooip.lazarus.modules.reclaim;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimBroadcasts;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimChatPrefix;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimDispatcher;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessages;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimRanks;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimServer;
import me.qiooip.lazarus.modules.reclaim.bukkit.ReclaimService;
import me.qiooip.lazarus.modules.reclaim.bukkit.command.ReclaimCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;

public final class ReclaimModule implements Module, ReclaimApi {

    private final ReclaimService service;
    private final ReclaimMessages messages;
    private final ReclaimServer server;
    private final CommandRegistrar commandRegistrar;

    public ReclaimModule(
        ProfilesApi profiles,
        ReclaimRanks ranks,
        ReclaimMessages messages,
        ReclaimDispatcher dispatcher,
        ReclaimChatPrefix chatPrefix,
        ReclaimBroadcasts broadcasts,
        ReclaimServer server,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new ReclaimService(profiles, ranks, messages, dispatcher, chatPrefix,
            broadcasts);
    }

    @Override
    public String name() {
        return "reclaim";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("reclaim", Collections.emptyList(),
            new ReclaimCommandHandler(this, this.messages, this.server));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public void performCommand(Player player) {
        this.service.performCommand(player);
    }
}
