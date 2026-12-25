package me.qiooip.lazarus.modules.signelevator.bukkit;

import me.qiooip.lazarus.modules.signelevator.api.SignElevatorClaims;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorCombat;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessage;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorMessages;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

public final class SignElevatorService implements Listener {

    private final SignElevatorSettings settings;
    private final SignElevatorMessages messages;
    private final SignElevatorClaims claims;
    private final SignElevatorCombat combat;
    private final ListenerRegistrar listenerRegistrar;
    private final Set<Material> materials;
    private boolean listenerRegistered;

    public SignElevatorService(
        SignElevatorSettings settings,
        SignElevatorMessages messages,
        SignElevatorClaims claims,
        SignElevatorCombat combat,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.combat = Objects.requireNonNull(combat, "combat");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.materials = EnumSet.of(Material.AIR, Material.WALL_SIGN, Material.SIGN_POST);
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        try {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
        } finally {
            this.materials.clear();
        }
    }

    private boolean isUpSign(Sign sign) {
        List<String> up = this.settings.elevatorUp();
        return IntStream.range(0, 4).allMatch(i -> sign.getLine(i).equalsIgnoreCase(up.get(i)));
    }

    private boolean isDownSign(Sign sign) {
        List<String> down = this.settings.elevatorDown();
        return IntStream.range(0, 4).allMatch(i -> sign.getLine(i).equalsIgnoreCase(down.get(i)));
    }

    private void findTeleportLocation(Player player, Location location, boolean up) {
        if(up) {
            location.add(0, 1, 0);

            for(int i = location.getBlockY(); i < location.getWorld().getMaxHeight(); i++, location.add(0, 1, 0)) {
                Material plusOne = location.getBlock().getRelative(BlockFace.UP).getType();
                Material plusTwo = location.getBlock().getRelative(BlockFace.UP, 2).getType();

                if(!this.materials.contains(plusOne) || !this.materials.contains(plusTwo)) continue;
                if(!this.isSolidGround(location.getBlock().getType())) continue;

                player.teleport(location.add(0.5, 1, 0.5).setDirection(player.getLocation().getDirection()));
                return;
            }
        } else {
            for(int i = location.getBlockY(); i > 0; i--, location.subtract(0, 1, 0)) {
                Material minusOne = location.getBlock().getRelative(BlockFace.DOWN).getType();
                Material minusTwo = location.getBlock().getRelative(BlockFace.DOWN, 2).getType();

                if(!this.materials.contains(minusOne) || !this.materials.contains(minusTwo)) continue;
                if(!this.isSolidGround(location.getBlock().getRelative(BlockFace.DOWN, 3).getType())) continue;

                player.teleport(location.add(0.5, -2, 0.5).setDirection(player.getLocation().getDirection()));
                return;
            }
        }

        player.sendMessage(this.messages.prefix() + this.messages.message(
            SignElevatorMessage.NO_VALID_LOCATION));
    }

    private boolean isSolidGround(Material material) {
        return material.isSolid() && material != Material.SIGN_POST && material != Material.WALL_SIGN;
    }

    private void teleport(Player player, Location location, boolean up) {
        if(this.settings.ownClaimOnly() && !this.claims.isInOwnClaim(player, location)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SignElevatorMessage.OWN_CLAIM_ONLY));
            return;
        }

        if(this.settings.disabledInCombat() && this.combat.isTagged(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SignElevatorMessage.DENY_COMBAT));
            return;
        }

        this.findTeleportLocation(player, location, up);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        if(!this.settings.enabled()) return;

        String[] lines = event.getLines();
        if(!lines[0].equalsIgnoreCase("[elevator]") && !lines[0].equalsIgnoreCase("[e]")) return;

        Player player = event.getPlayer();

        if(lines[1].equalsIgnoreCase("up")) {
            List<String> format = this.settings.elevatorUp();
            IntStream.range(0, 4).forEach(i -> event.setLine(i, format.get(i)));
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SignElevatorMessage.CREATED));
            return;
        }

        if(lines[1].equalsIgnoreCase("down")) {
            List<String> format = this.settings.elevatorDown();
            IntStream.range(0, 4).forEach(i -> event.setLine(i, format.get(i)));
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SignElevatorMessage.CREATED));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.settings.enabled()) return;
        if(event.getBlock().getType() != Material.SIGN_POST && event.getBlock().getType() != Material.WALL_SIGN) return;

        Sign sign = (Sign) event.getBlock().getState();
        if(!this.isUpSign(sign) && !this.isDownSign(sign)) return;

        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            SignElevatorMessage.DESTROYED));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(!this.settings.enabled() || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if(event.getClickedBlock().getType() != Material.SIGN_POST && event.getClickedBlock().getType() != Material.WALL_SIGN) return;

        Sign sign = (Sign) event.getClickedBlock().getState();

        if(this.isUpSign(sign)) {
            this.teleport(event.getPlayer(), sign.getLocation().clone(), true);
            event.setUseInteractedBlock(Result.DENY);
        } else if(this.isDownSign(sign)) {
            this.teleport(event.getPlayer(), sign.getLocation().clone(), false);
            event.setUseInteractedBlock(Result.DENY);
        }
    }
}
