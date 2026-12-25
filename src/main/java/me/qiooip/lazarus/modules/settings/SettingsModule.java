package me.qiooip.lazarus.modules.settings;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.settings.api.SettingsApi;
import me.qiooip.lazarus.modules.settings.api.SettingsConfig;
import me.qiooip.lazarus.modules.settings.api.SettingsInventories;
import me.qiooip.lazarus.modules.settings.api.SettingsMessages;
import me.qiooip.lazarus.modules.settings.api.SettingsServer;
import me.qiooip.lazarus.modules.settings.bukkit.SettingsService;
import me.qiooip.lazarus.modules.settings.bukkit.command.SettingsCommandHandler;
import me.qiooip.lazarus.modules.settings.bukkit.command.SettingsToggleOption;
import me.qiooip.lazarus.modules.settings.bukkit.command.ToggleSettingsCommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

public final class SettingsModule implements Module, SettingsApi {

    private final SettingsService service;
    private final SettingsMessages messages;
    private final CommandRegistrar commandRegistrar;

    public SettingsModule(
        ProfilesApi profiles,
        SettingsConfig config,
        SettingsMessages messages,
        SettingsInventories inventories,
        SettingsServer server,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.service = new SettingsService(profiles, config, messages, inventories, server, listenerRegistrar);
    }

    @Override
    public String name() {
        return "settings";
    }

    @Override
    public void start() {
        this.service.start();
        this.commandRegistrar.register("settings", Collections.emptyList(),
            new SettingsCommandHandler(this, this.messages));
        this.commandRegistrar.register("togglechat", Collections.singletonList("tchat"),
            new ToggleSettingsCommandHandler(this, this.messages, SettingsToggleOption.PUBLIC_CHAT, null));
        this.commandRegistrar.register("togglecobble", Arrays.asList("tcobble", "cobble"),
            new ToggleSettingsCommandHandler(this, this.messages, SettingsToggleOption.COBBLE, "lazarus.cobble"));
        this.commandRegistrar.register("toggledeathmessages", Collections.singletonList("tdeathmessages"),
            new ToggleSettingsCommandHandler(this, this.messages, SettingsToggleOption.DEATH_MESSAGES, null));
        this.commandRegistrar.register("togglefoundore", Collections.singletonList("tfoundore"),
            new ToggleSettingsCommandHandler(this, this.messages, SettingsToggleOption.FOUND_ORE, null));
        this.commandRegistrar.register("togglelightning", Collections.singletonList("tlightning"),
            new ToggleSettingsCommandHandler(this, this.messages, SettingsToggleOption.LIGHTNING, null));
        this.commandRegistrar.register("togglescoreboard", Arrays.asList("togglesb", "tscoreboard"),
            new ToggleSettingsCommandHandler(this, this.messages, SettingsToggleOption.SCOREBOARD, null));
    }

    @Override
    public void stop() {
        this.service.stop();
    }

    @Override
    public Inventory getSettingsInventory(Player player) {
        return this.service.getSettingsInventory(player);
    }

    @Override
    public void togglePublicChat(Player player) {
        this.service.togglePublicChat(player);
    }

    @Override
    public void toggleCobble(Player player) {
        this.service.toggleCobble(player);
    }

    @Override
    public void toggleDeathMessages(Player player) {
        this.service.toggleDeathMessages(player);
    }

    @Override
    public void toggleFoundOre(Player player) {
        this.service.toggleFoundOre(player);
    }

    @Override
    public void toggleLightning(Player player) {
        this.service.toggleLightning(player);
    }

    @Override
    public void toggleScoreboard(Player player) {
        this.service.toggleScoreboard(player);
    }
}
