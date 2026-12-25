package me.qiooip.lazarus.modules.king;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.api.KingBroadcasts;
import me.qiooip.lazarus.modules.king.api.KingEvents;
import me.qiooip.lazarus.modules.king.api.KingFormatter;
import me.qiooip.lazarus.modules.king.api.KingMessages;
import me.qiooip.lazarus.modules.king.api.KingPlayers;
import me.qiooip.lazarus.modules.king.api.KingRewards;
import me.qiooip.lazarus.modules.king.api.KingSettings;
import me.qiooip.lazarus.modules.king.bukkit.KingService;
import me.qiooip.lazarus.modules.king.bukkit.command.KillTheKingCommandExecutor;
import me.qiooip.lazarus.modules.kits.api.KitsApi;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;

import java.time.Clock;
import java.util.Arrays;
import java.util.Objects;

public final class KingModule implements Module, KingApi {

    private final KingService service;
    private final KingMessages messages;
    private final KingPlayers players;
    private final KingBroadcasts broadcasts;
    private final CommandRegistrar commandRegistrar;

    private KillTheKingCommandExecutor command;

    public KingModule(
        KitsApi kits,
        KingSettings settings,
        KingMessages messages,
        KingBroadcasts broadcasts,
        KingFormatter formatter,
        KingRewards rewards,
        KingEvents events,
        KingPlayers players,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar,
        Clock clock
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.players = Objects.requireNonNull(players, "players");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new KingService(kits, settings, messages, broadcasts, formatter, rewards, events,
            listenerRegistrar, clock);
    }

    @Override
    public String name() {
        return "king";
    }

    @Override
    public void start() {
        this.service.start();
        this.command = new KillTheKingCommandExecutor(this, this.messages, this.players, this.broadcasts);
        this.commandRegistrar.register("killtheking", Arrays.asList("ktk", "king"), this.command);
    }

    @Override
    public void stop() {
        try {
            this.service.stop();
        } finally {
            if(this.command != null) {
                this.command.disable();
            }
        }
    }

    @Override
    public boolean isActive() {
        return this.service.isActive();
    }

    @Override
    public void startKillTheKing(Player kingPlayer) {
        this.service.startKillTheKing(kingPlayer);
    }

    @Override
    public void stopKillTheKing(boolean death) {
        this.service.stopKillTheKing(death);
    }

    @Override
    public String getKingName() {
        return this.service.getKingName();
    }

    @Override
    public String getKingWorld() {
        return this.service.getKingWorld();
    }

    @Override
    public String getKingLocation() {
        return this.service.getKingLocation();
    }

    @Override
    public String getKingLocationString() {
        return this.service.getKingLocationString();
    }

    @Override
    public String getTimeLasted() {
        return this.service.getTimeLasted();
    }
}
