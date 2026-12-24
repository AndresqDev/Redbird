package me.qiooip.lazarus.modules.deathban.bukkit;

import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.api.DeathbanLoadResult;
import me.qiooip.lazarus.modules.deathban.api.DeathbanLives;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;
import me.qiooip.lazarus.modules.deathban.api.DeathbanRepository;
import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import me.qiooip.lazarus.modules.deathban.api.DeathbanSettings;
import me.qiooip.lazarus.modules.deathban.domain.BanTimeRule;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class DeathbanService implements DeathbanApi, Listener {

    private final DeathbanRepository repository;
    private final DeathbanSettings settings;
    private final DeathbanMessages messages;
    private final DeathbanLives lives;
    private final DeathbanServer server;
    private final ListenerRegistrar listenerRegistrar;
    private final Clock clock;
    private final List<BanTimeRule> deathBanTimes;
    private final List<UUID> confirmations;

    private Map<UUID, Deathban> deathbans;
    private boolean listenerRegistered;
    private boolean started;

    public DeathbanService(
        DeathbanRepository repository,
        DeathbanSettings settings,
        DeathbanMessages messages,
        DeathbanLives lives,
        DeathbanServer server,
        ListenerRegistrar listenerRegistrar,
        Clock clock
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.lives = Objects.requireNonNull(lives, "lives");
        this.server = Objects.requireNonNull(server, "server");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.clock = Objects.requireNonNull(clock, "clock");

        this.deathBanTimes = new ArrayList<>();
        this.confirmations = new ArrayList<>();
    }

    public void start() {
        DeathbanLoadResult result = this.repository.load();
        this.deathbans = result.getDeathbans();
        this.deathbans.keySet().removeIf(uuid -> !this.isDeathBanned(uuid));
        if(result.isAnnounceLoaded()) {
            this.server.logLoaded(this.deathbans.size());
        }

        this.deathBanTimes.clear();
        this.deathBanTimes.addAll(this.settings.banTimes());

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started) {
                this.saveDeathbans(true);
            }
        } finally {
            if(this.deathbans != null) {
                this.deathbans.clear();
            }
            this.confirmations.clear();
            this.deathBanTimes.clear();

            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
            this.started = false;
        }
    }

    private void saveDeathbans(boolean disable) {
        if(this.deathbans == null) return;

        this.repository.save(this.deathbans);

        if(disable) this.server.logSaved(this.deathbans.size());
    }

    @Override
    public int getBanTime(Player player) {
        return this.deathBanTimes.stream().filter(time -> player.hasPermission(time.getPermission()))
            .findFirst().map(BanTimeRule::getMinutes).orElse(this.settings.defaultBanMinutes()) * 60 * 1000;
    }

    @Override
    public boolean isDeathBanned(UUID uuid) {
        return this.deathbans.containsKey(uuid) && this.deathbans.get(uuid).getBannedUntil() > this.clock.millis();
    }

    @Override
    public Deathban getDeathban(UUID uuid) {
        return this.deathbans.get(uuid);
    }

    @Override
    public int getLives(OfflinePlayer offlinePlayer) {
        return this.lives.getLives(offlinePlayer);
    }

    @Override
    public void deleteAllDeathbans(boolean log) {
        int deleted = this.deathbans.size();

        this.deathbans.clear();
        this.server.runAsync(() -> this.saveDeathbans(false));

        if(log) {
            this.server.logDeleted(deleted);
        }
    }

    @Override
    public void revivePlayer(UUID uuid) {
        this.deathbans.remove(uuid);
        this.server.runAsync(() -> this.saveDeathbans(false));
    }

    @Override
    public void revivePlayer(CommandSender sender, OfflinePlayer target) {
        if(!this.isDeathBanned(target.getUniqueId())) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.DEATHBAN_PLAYER_NOT_DEATHBANNED)
                .replace("<player>", target.getName()));
            return;
        }

        this.revivePlayer(target.getUniqueId());

        this.server.broadcastStaff(this.messages.prefix() + this.messages.message(DeathbanMessage.DEATHBAN_REVIVED_PLAYER)
            .replace("<player>", sender.getName())
            .replace("<target>", target.getName()));
    }

    @Override
    public void checkStatus(CommandSender sender, OfflinePlayer target) {
        if(!this.isDeathBanned(target.getUniqueId())) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.DEATHBAN_PLAYER_NOT_DEATHBANNED)
                .replace("<player>", target.getName()));
            return;
        }

        Deathban deathban = this.getDeathban(target.getUniqueId());
        long remaining = deathban.getBannedUntil() - this.clock.millis();
        String duration = remaining <= 0 ? "Unbanned" : durationWords(remaining);

        this.messages.deathbanCommandCheck().forEach(message -> sender.sendMessage(message
            .replace("<player>", target.getName())
            .replace("<duration>", duration)
            .replace("<reason>", deathban.getReason())
            .replace("<location>", deathban.getLocation())));
    }

    @Override
    public void sendLivesCount(CommandSender sender) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return;
        }

        Player player = (Player) sender;
        this.sendLivesCount(sender, player);
    }

    @Override
    public void sendLivesCount(CommandSender sender, OfflinePlayer target) {
        if(sender == target) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_CHECK_SELF)
                .replace("<lives>", String.valueOf(this.lives.getLives(target))));
            return;
        }

        sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_CHECK_OTHERS)
            .replace("<player>", target.getName())
            .replace("<lives>", String.valueOf(this.lives.getLives(target))));
    }

    private boolean checkLivesZero(Player player) {
        if(this.lives.getLives(player) > 0) return true;

        player.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_ZERO_LIVES));
        return false;
    }

    @Override
    public void reviveUsingLives(CommandSender sender, OfflinePlayer target) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return;
        }

        Player player = (Player) sender;

        if(!this.isDeathBanned(target.getUniqueId())) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_PLAYER_NOT_DEATHBANNED)
                .replace("<player>", target.getName()));
            return;
        }

        if(!this.checkLivesZero(player)) return;

        this.lives.subtractLives(player, 1);

        this.revivePlayer(target.getUniqueId());

        player.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SUCCESSFULLY_REVIVED_PLAYER)
            .replace("<player>", target.getName()));
    }

    @Override
    public void sendLives(CommandSender sender, OfflinePlayer target, String amount) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return;
        }

        if(!isInteger(amount)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        Player player = (Player) sender;

        if(player == target) {
            player.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_CAN_NOT_SEND_LIVES_TO_YOURSELF));
            return;
        }

        if(!this.checkLivesZero(player)) return;

        int lives = Math.abs(Integer.parseInt(amount));

        if(this.lives.getLives(player) < lives) {
            player.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_NOT_ENOUGH_LIVES)
                .replace("<amount>", String.valueOf(lives)));
            return;
        }

        this.lives.subtractLives(player, lives);
        this.lives.addLives(target, lives);

        player.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SUCCESSFULLY_SENT_LIVES)
            .replace("<amount>", String.valueOf(lives))
            .replace("<player>", target.getName()));

        if(target.isOnline()) {
            target.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SUCCESSFULLY_RECEIVED_LIVES)
                .replace("<amount>", String.valueOf(lives))
                .replace("<player>", player.getName()));
        }
    }

    @Override
    public void changeLives(CommandSender sender, OfflinePlayer target, String amount, boolean addLives) {
        if(!isInteger(amount)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.COMMANDS_INVALID_NUMBER));
            return;
        }

        if(addLives) {
            this.lives.addLives(target, Math.abs(Integer.parseInt(amount)));

            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_ADDED)
                .replace("<amount>", amount)
                .replace("<player>", target.getName()));

            if(target.isOnline()) {
                target.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_ADD_RECEIVED)
                    .replace("<amount>", amount)
                    .replace("<player>", sender.getName()));
            }
        } else {
            this.lives.setLives(target, Math.abs(Integer.parseInt(amount)));

            sender.sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SET)
                .replace("<amount>", amount)
                .replace("<player>", target.getName()));

            if(target.isOnline()) {
                target.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(DeathbanMessage.LIVES_SET_RECEIVED)
                    .replace("<amount>", amount)
                    .replace("<player>", sender.getName()));
            }
        }
    }

    @Override
    public void deathbanPlayer(Player player, Location location, int time, String reason) {
        this.server.saveInventoryUponDeath(player);

        if(!this.settings.enabled() || player.hasPermission("lazarus.deathban.bypass")) return;
        if(this.settings.kitmapModeEnabled() && this.settings.kitmapDisableDeathban()) return;
        if(!this.server.isDeathbanFaction(player)) return;

        if(this.server.fireDeathbanEvent(player)) return;

        if(time != 0) {
            Deathban deathban = new Deathban();
            deathban.setBannedUntil(this.clock.millis() + time);
            deathban.setReason(reason);
            deathban.setLocation(this.server.formatLocation(location));

            this.deathbans.put(player.getUniqueId(), deathban);
            this.server.runSyncLater(() -> this.kickPlayer(player, reason), 20L);
        }
    }

    private void kickPlayer(Player player, String reason) {
        String kickMessage;

        if(this.server.isEotwActive()) {
            kickMessage = this.messages.message(DeathbanMessage.DEATHBAN_EOTW_MESSAGE);
        } else {
            kickMessage = this.messages.message(DeathbanMessage.DEATHBAN_BAN_MESSAGE)
                .replace("<time>", durationWords(this.getBanTime(player)))
                .replace("<reason>", reason);
        }

        this.server.kick(player, kickMessage);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        this.deathbanPlayer(player, player.getLocation(), this.getBanTime(player), event.getDeathMessage());
    }

    @EventHandler
    public void onAsyncPlayerPreLoginEvent(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();

        if(!this.isDeathBanned(uuid)) {
            if(!this.deathbans.containsKey(uuid) || !this.server.isEotwActive()) return;

            event.disallow(Result.KICK_BANNED, this.messages.message(DeathbanMessage.DEATHBAN_EOTW_MESSAGE));
            return;
        }

        if(this.server.isEotwActive()) {
            event.disallow(Result.KICK_BANNED, this.messages.message(DeathbanMessage.DEATHBAN_EOTW_MESSAGE));
            return;
        }

        Deathban deathban = this.getDeathban(uuid);
        int lives = this.lives.getLives(uuid);

        if(lives <= 0) {
            event.disallow(Result.KICK_BANNED, this.messages.message(DeathbanMessage.DEATHBAN_BAN_MESSAGE)
                .replace("<time>", formatDeathban(deathban.getBannedUntil()))
                .replace("<reason>", deathban.getReason()));

            return;
        }

        if(this.confirmations.contains(uuid)) {
            this.lives.subtractLives(uuid, 1);
            this.deathbans.remove(uuid);
            this.confirmations.remove(uuid);
            event.allow();
            return;
        }

        this.confirmations.add(uuid);

        event.disallow(Result.KICK_BANNED, this.messages.message(DeathbanMessage.DEATHBAN_BAN_MESSAGE)
            .replace("<time>", formatDeathban(deathban.getBannedUntil()))
            .replace("<reason>", deathban.getReason()) + "\n\n"
            + this.messages.message(DeathbanMessage.DEATHBAN_JOIN_AGAIN_FOR_REVIVE)
            .replace("<amount>", String.valueOf(lives)));
    }

    private String formatDeathban(long bannedUntil) {
        return durationWords(bannedUntil - this.clock.millis());
    }

    private static String durationWords(long millis) {
        return DurationFormatUtils.formatDurationWords(millis, true, true);
    }

    private static boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException e) {
            return false;
        }
    }
}
