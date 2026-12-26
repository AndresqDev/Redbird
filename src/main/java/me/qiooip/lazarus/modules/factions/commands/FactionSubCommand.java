package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsAsync;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsClaims;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsDeathban;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEconomy;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEotw;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsFormatting;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsKoth;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLog;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsMessages;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsProfiles;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSelections;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsServer;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsSettings;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTab;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTimers;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsVanish;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class FactionSubCommand {

    private final FactionsCommandContext context;
    private final String name;
    private final List<String> aliases;
    private final String permission;
    private final boolean forPlayersOnly;
    private final boolean executeAsync;

    protected FactionSubCommand(
        FactionsCommandContext context,
        String name,
        List<String> aliases,
        String permission,
        boolean forPlayersOnly,
        boolean executeAsync
    ) {
        this.context = Objects.requireNonNull(context, "context");
        this.name = Objects.requireNonNull(name, "name");
        this.aliases = aliases == null ? Collections.emptyList() : aliases;
        this.permission = permission;
        this.forPlayersOnly = forPlayersOnly;
        this.executeAsync = executeAsync;
    }

    protected FactionSubCommand(FactionsCommandContext context, String name) {
        this(context, name, Collections.emptyList(), null, false, false);
    }

    protected FactionSubCommand(FactionsCommandContext context, String name, boolean forPlayersOnly) {
        this(context, name, Collections.emptyList(), null, forPlayersOnly, false);
    }

    protected FactionSubCommand(FactionsCommandContext context, String name, String permission) {
        this(context, name, Collections.emptyList(), permission, false, false);
    }

    protected FactionSubCommand(
        FactionsCommandContext context,
        String name,
        String permission,
        boolean forPlayersOnly
    ) {
        this(context, name, Collections.emptyList(), permission, forPlayersOnly, false);
    }

    protected FactionSubCommand(FactionsCommandContext context, String name, List<String> aliases) {
        this(context, name, aliases, null, false, false);
    }

    protected FactionSubCommand(
        FactionsCommandContext context,
        String name,
        List<String> aliases,
        String permission
    ) {
        this(context, name, aliases, permission, false, false);
    }

    protected FactionSubCommand(
        FactionsCommandContext context,
        String name,
        List<String> aliases,
        String permission,
        boolean forPlayersOnly
    ) {
        this(context, name, aliases, permission, forPlayersOnly, false);
    }

    public String getName() {
        return this.name;
    }

    public List<String> getAliases() {
        return this.aliases;
    }

    public String getPermission() {
        return this.permission;
    }

    public boolean isForPlayersOnly() {
        return this.forPlayersOnly;
    }

    public boolean isExecuteAsync() {
        return this.executeAsync;
    }

    protected FactionsApi api() {
        return this.context.api();
    }

    protected FactionsCommandsSettings settings() {
        return this.context.settings();
    }

    protected FactionsCommandsMessages messages() {
        return this.context.messages();
    }

    protected FactionsCommandsFormatting formatting() {
        return this.context.formatting();
    }

    protected FactionsCommandsServer server() {
        return this.context.server();
    }

    protected FactionsCommandsAsync async() {
        return this.context.async();
    }

    protected FactionsCommandsClaims claims() {
        return this.context.claims();
    }

    protected FactionsCommandsSelections selections() {
        return this.context.selections();
    }

    protected FactionsCommandsTimers timers() {
        return this.context.timers();
    }

    protected FactionsCommandsEconomy economy() {
        return this.context.economy();
    }

    protected FactionsCommandsProfiles profiles() {
        return this.context.profiles();
    }

    protected FactionsCommandsDeathban deathban() {
        return this.context.deathban();
    }

    protected FactionsCommandsLeaderboards leaderboards() {
        return this.context.leaderboards();
    }

    protected FactionsCommandsKoth koth() {
        return this.context.koth();
    }

    protected FactionsCommandsTab tab() {
        return this.context.tab();
    }

    protected FactionsCommandsVanish vanish() {
        return this.context.vanish();
    }

    protected FactionsCommandsEotw eotw() {
        return this.context.eotw();
    }

    protected FactionsCommandsLog log() {
        return this.context.log();
    }

    protected String prefix() {
        return this.messages().factionPrefix();
    }

    protected boolean checkConsoleSender(CommandSender sender) {
        if(sender instanceof ConsoleCommandSender) {
            sender.sendMessage(this.prefix() + this.messages().commandsForPlayersOnly());
            return false;
        }
        return true;
    }

    protected boolean checkOfflinePlayer(CommandSender sender, OfflinePlayer offlinePlayer, String name) {
        if(!offlinePlayer.hasPlayedBefore() && !offlinePlayer.isOnline()) {
            sender.sendMessage(this.prefix() + this.messages().commandsPlayerNotFound().replace("<player>", name));
            return false;
        }
        return true;
    }

    protected boolean checkPlayer(CommandSender sender, Player player, String name) {
        if(player == null) {
            sender.sendMessage(this.prefix() + this.messages().commandsPlayerNotOnline().replace("<player>", name));
            return false;
        }
        return true;
    }

    protected boolean checkNumber(CommandSender sender, String number) {
        if(!this.formatting().isInteger(number)) {
            sender.sendMessage(this.prefix() + this.messages().commandsInvalidNumber());
            return false;
        }
        return true;
    }

    public abstract void execute(CommandSender sender, String[] args);
}
