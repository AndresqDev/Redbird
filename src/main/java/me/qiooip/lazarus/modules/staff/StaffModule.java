package me.qiooip.lazarus.modules.staff;

import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.staff.api.StaffAttackers;
import me.qiooip.lazarus.modules.staff.api.StaffBroadcasts;
import me.qiooip.lazarus.modules.staff.api.StaffCapzones;
import me.qiooip.lazarus.modules.staff.api.StaffClickableBlocks;
import me.qiooip.lazarus.modules.staff.api.StaffEvents;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;
import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.StaffPlayers;
import me.qiooip.lazarus.modules.staff.api.StaffScheduler;
import me.qiooip.lazarus.modules.staff.api.StaffSettings;
import me.qiooip.lazarus.modules.staff.api.StaffTabRelations;
import me.qiooip.lazarus.modules.staff.api.StaffTargetStats;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.staff.bukkit.StaffModeService;
import me.qiooip.lazarus.modules.staff.bukkit.VanishService;
import me.qiooip.lazarus.modules.staff.bukkit.command.HideStaffCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.InventoryInspectCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.RandomTeleportCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.StaffModeCommand;
import me.qiooip.lazarus.modules.staff.bukkit.command.VanishCommand;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class StaffModule implements Module, StaffModeApi, VanishApi {

    private final StaffModeService staffModeService;
    private final VanishService vanishService;
    private final StaffMessages messages;
    private final StaffPlayers players;
    private final StaffBroadcasts broadcasts;
    private final CommandRegistrar commandRegistrar;

    private boolean active;

    public StaffModule(
        StaffSettings settings,
        StaffMessages messages,
        StaffPlayers players,
        StaffBroadcasts broadcasts,
        StaffCapzones capzones,
        StaffTabRelations tabRelations,
        StaffTargetStats targetStats,
        StaffAttackers attackers,
        StaffEvents events,
        StaffScheduler scheduler,
        StaffClickableBlocks clickableBlocks,
        ListenerRegistrar listenerRegistrar,
        CommandRegistrar commandRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.players = Objects.requireNonNull(players, "players");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.commandRegistrar = Objects.requireNonNull(commandRegistrar, "commandRegistrar");
        this.vanishService = new VanishService(settings, messages, players, broadcasts, capzones, attackers,
            clickableBlocks, listenerRegistrar);
        this.staffModeService = new StaffModeService(settings, messages, players, this.vanishService, capzones,
            tabRelations, targetStats, attackers, events, scheduler, listenerRegistrar);
    }

    @Override
    public String name() {
        return "staff";
    }

    @Override
    public void start() {
        this.active = true;
        this.staffModeService.start();
        this.vanishService.start();

        this.commandRegistrar.register("staffmode", Arrays.asList("staff", "mod"),
            new StaffModeCommand(this.messages, this, this.players, this.broadcasts));
        this.commandRegistrar.register("vanish", Collections.singletonList("v"),
            new VanishCommand(this.messages, this, this.players, this.broadcasts));
        this.commandRegistrar.register("hidestaff", Collections.emptyList(),
            new HideStaffCommand(this.messages, this));
        this.commandRegistrar.register("inventoryinspect", Arrays.asList("invinspect", "invi", "ii"),
            new InventoryInspectCommand(this.messages, this, this.players));
        this.commandRegistrar.register("randomteleport", Arrays.asList("randomtp", "rtp"),
            new RandomTeleportCommand(this.messages, this));
    }

    @Override
    public void stop() {
        try {
            if(this.active) {
                this.staffModeService.stop();
                this.vanishService.stop();
            }
        } finally {
            this.active = false;
        }
    }

    @Override
    public void toggleStaffMode(Player player) {
        this.staffModeService.toggleStaffMode(player);
    }

    @Override
    public boolean isInStaffMode(Player player) {
        return this.staffModeService.isInStaffMode(player);
    }

    @Override
    public boolean isInStaffModeOrVanished(UUID uuid) {
        return this.staffModeService.isInStaffModeOrVanished(uuid);
    }

    @Override
    public boolean isInStaffModeOrVanished(Player player) {
        return this.staffModeService.isInStaffModeOrVanished(player);
    }

    @Override
    public void inventoryInspect(Player player, Player target) {
        this.staffModeService.inventoryInspect(player, target);
    }

    @Override
    public void randomTeleport(Player player) {
        this.staffModeService.randomTeleport(player);
    }

    @Override
    public Inventory previewInventory(Player target) {
        return this.staffModeService.previewInventory(target);
    }

    @Override
    public void toggleVanish(Player player) {
        this.vanishService.toggleVanish(player);
    }

    @Override
    public boolean isVanished(Player player) {
        return this.vanishService.isVanished(player);
    }

    @Override
    public boolean isVanished(UUID uuid) {
        return this.vanishService.isVanished(uuid);
    }

    @Override
    public List<UUID> getAllVanished() {
        return this.vanishService.getAllVanished();
    }

    @Override
    public void toggleHideStaff(Player player) {
        this.vanishService.toggleHideStaff(player);
    }

    @Override
    public void toggleVanishBuild(Player player) {
        this.vanishService.toggleVanishBuild(player);
    }

    @Override
    public int vanishedAmount() {
        return this.vanishService.vanishedAmount();
    }
}
