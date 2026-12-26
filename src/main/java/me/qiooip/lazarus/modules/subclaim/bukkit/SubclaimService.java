package me.qiooip.lazarus.modules.subclaim.bukkit;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimEotw;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimFactions;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimMessages;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimRole;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.material.Attachable;
import org.bukkit.material.MaterialData;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class SubclaimService implements Listener {

    private final SubclaimSettings settings;
    private final SubclaimFactions factions;
    private final SubclaimEotw eotw;
    private final SubclaimMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final List<BlockFace> signFaces;
    private boolean listenerRegistered;

    public SubclaimService(
        SubclaimSettings settings,
        SubclaimFactions factions,
        SubclaimEotw eotw,
        SubclaimMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.eotw = Objects.requireNonNull(eotw, "eotw");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.signFaces = Arrays.asList(BlockFace.UP, BlockFace.NORTH, BlockFace.EAST,
            BlockFace.SOUTH, BlockFace.WEST);
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private boolean isSubclaimable(Block block) {
        return block.getType() == Material.CHEST || block.getType() == Material.TRAPPED_CHEST;
    }

    private Sign getSign(Block block) {
        for(BlockFace face : this.signFaces) {
            Block relative = block.getRelative(face);
            if(relative.getType() != Material.SIGN_POST
                && relative.getType() != Material.WALL_SIGN) continue;

            BlockState state = relative.getState();

            Attachable attachable = (Attachable) state.getData();
            if(!relative.getRelative(attachable.getAttachedFace()).equals(block)) continue;

            return (Sign) state;
        }

        return null;
    }

    private Block getBlockAttachedTo(Block block) {
        MaterialData data = block.getState().getData();
        if(!(data instanceof Attachable)) return block.getRelative(BlockFace.DOWN);

        return block.getRelative(((Attachable) data).getAttachedFace());
    }

    private String shortenName(Player player) {
        return player.getName().length() > 15
            ? player.getName().substring(0, 15) : player.getName();
    }

    private String[] getSubclaim(Block block) {
        if(block.getType() != Material.CHEST && block.getType() != Material.TRAPPED_CHEST) return null;

        Chest chest = (Chest) block.getState();

        if(chest.getInventory().getHolder() instanceof DoubleChest) {
            DoubleChest doubleChest = (DoubleChest) chest.getInventory().getHolder();

            Sign sign1 = this.getSign(((BlockState) doubleChest.getLeftSide()).getBlock());
            Sign sign2 = this.getSign(((BlockState) doubleChest.getRightSide()).getBlock());

            if(sign1 != null && sign1.getLine(0).equalsIgnoreCase(
                this.settings.signTitle())) return sign1.getLines();
            if(sign2 != null && sign2.getLine(0).equalsIgnoreCase(
                this.settings.signTitle())) return sign2.getLines();

            return null;
        }

        Sign sign = this.getSign(chest.getBlock());
        if(sign != null && sign.getLine(0).equalsIgnoreCase(
            this.settings.signTitle())) return sign.getLines();

        return null;
    }

    private void sendCreationMessage(Player player, Block block) {
        Location location = block.getLocation();

        this.factions.sendFactionMessage(player, this.messages.prefix()
            + this.messages.successfullyCreated()
            .replace("<player>", player.getName())
            .replace("<x>", String.valueOf(location.getBlockX()))
            .replace("<y>", String.valueOf(location.getBlockY()))
            .replace("<z>", String.valueOf(location.getBlockZ())));
    }

    private boolean containsName(Player player, String[] lines) {
        return lines[1].equalsIgnoreCase(this.shortenName(player))
            || lines[2].equalsIgnoreCase(this.shortenName(player))
            || lines[3].equalsIgnoreCase(this.shortenName(player));
    }

    private void createSubclaim(SignChangeEvent event, Player player, Block block,
                                String denyMessage, String signLine, boolean condition) {
        if(!condition) {
            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + denyMessage);
            return;
        }

        event.setLine(0, this.settings.signTitle());
        event.setLine(1, signLine);
        this.sendCreationMessage(player, block);
    }

    private void checkBreak(BlockBreakEvent event, Player player, boolean chest,
                            boolean condition) {
        if(condition) return;

        event.setCancelled(true);
        player.sendMessage(this.messages.prefix() + (chest
            ? this.messages.canNotDestroySubclaim() : this.messages.canNotDestroySign()));
    }

    private void checkOpen(PlayerInteractEvent event, Player player, boolean condition) {
        if(condition) return;

        event.setCancelled(true);
        player.sendMessage(this.messages.prefix() + this.messages.canNotOpen());
    }

    @EventHandler(ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        Block block = this.getBlockAttachedTo(event.getBlock());
        if(!this.isSubclaimable(block)) return;

        String[] lines = event.getLines();
        if(!lines[0].equalsIgnoreCase("[subclaim]") && !lines[0].equalsIgnoreCase("[s]")) return;

        Player player = event.getPlayer();

        if(!this.factions.hasFaction(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.notInFaction());
            return;
        }

        if(!this.factions.isSameFactionAt(player, block)) {
            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + this.messages.notInOwnClaim());
            return;
        }

        if(this.getSubclaim(block) != null) {
            event.setCancelled(true);
            player.sendMessage(this.messages.prefix() + this.messages.alreadyExists());
            return;
        }

        SubclaimRole role = this.factions.role(player);

        switch(lines[1].toLowerCase()) {
            case "leader":
                this.createSubclaim(event, player, block, this.messages.mustBeLeader(),
                    this.settings.leaderOnly(), role == SubclaimRole.LEADER);
                break;
            case "coleader":
                this.createSubclaim(event, player, block, this.messages.mustBeCoLeader(),
                    this.settings.coLeadersOnly(), role.isAtLeast(SubclaimRole.CO_LEADER));
                break;
            case "officer":
            case "captain":
                this.createSubclaim(event, player, block, this.messages.mustBeCaptain(),
                    this.settings.captainsOnly(), role.isAtLeast(SubclaimRole.CAPTAIN));
                break;
            default: {
                if(!role.isAtLeast(SubclaimRole.CAPTAIN)) return;

                event.setLine(0, this.settings.signTitle());

                if(lines[1] == null || lines[1].isEmpty()) {
                    event.setLine(1, player.getName());
                }

                this.sendCreationMessage(player, block);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if(!this.isSubclaimable(block)) return;

        String[] lines = this.getSubclaim(block);
        if(lines == null) return;

        Player player = event.getPlayer();

        if(player.hasPermission("lazarus.subclaim.bypass")) return;
        if(this.eotw.isActive()) return;
        if(!this.factions.hasFaction(player)) return;
        if(!this.factions.isSameNonRaidableFactionAt(player, block)) return;

        SubclaimRole role = this.factions.role(player);

        if(lines[1].equalsIgnoreCase(this.settings.leaderOnly())) {
            this.checkOpen(event, player, role == SubclaimRole.LEADER);
        } else if(lines[1].equalsIgnoreCase(this.settings.coLeadersOnly())) {
            this.checkOpen(event, player, role.isAtLeast(SubclaimRole.CO_LEADER));
        } else if(lines[1].equalsIgnoreCase(this.settings.captainsOnly())) {
            this.checkOpen(event, player, role.isAtLeast(SubclaimRole.CAPTAIN));
        } else if(!this.containsName(player, lines)) {
            this.checkOpen(event, player, role.isAtLeast(SubclaimRole.CAPTAIN));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if(!this.isSubclaimable(block)) return;

        String[] lines = this.getSubclaim(block);
        if(lines == null) return;

        Player player = event.getPlayer();

        if(player.hasPermission("lazarus.subclaim.bypass")) return;
        if(this.eotw.isActive()) return;
        if(!this.factions.hasFaction(player)) return;
        if(!this.factions.isSameNonRaidableFactionAt(player, block)) return;

        SubclaimRole role = this.factions.role(player);

        if(lines[1].equalsIgnoreCase(this.settings.leaderOnly())) {
            this.checkBreak(event, player, true, role == SubclaimRole.LEADER);
        } else if(lines[1].equalsIgnoreCase(this.settings.coLeadersOnly())) {
            this.checkBreak(event, player, true, role.isAtLeast(SubclaimRole.CO_LEADER));
        } else if(lines[1].equalsIgnoreCase(this.settings.captainsOnly())) {
            this.checkBreak(event, player, true, role.isAtLeast(SubclaimRole.CAPTAIN));
        } else {
            this.checkBreak(event, player, true, role.isAtLeast(SubclaimRole.CAPTAIN));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSignBreakEvent(BlockBreakEvent event) {
        if(this.eotw.isActive()) return;
        if(event.getPlayer().hasPermission("lazarus.subclaim.bypass")) return;

        Block block = event.getBlock();
        if(block.getType() != Material.WALL_SIGN && block.getType() != Material.SIGN_POST) return;

        Sign sign = (Sign) block.getState();
        if(!sign.getLine(0).equalsIgnoreCase(this.settings.signTitle())) return;

        Player player = event.getPlayer();

        if(!this.factions.hasFaction(player)) return;
        if(!this.factions.isSameNonRaidableFactionAt(player, block)) return;

        String[] lines = sign.getLines();
        SubclaimRole role = this.factions.role(player);

        if(lines[1].equalsIgnoreCase(this.settings.leaderOnly())) {
            this.checkBreak(event, player, false, role == SubclaimRole.LEADER);
        } else if(lines[1].equalsIgnoreCase(this.settings.coLeadersOnly())) {
            this.checkBreak(event, player, false, role.isAtLeast(SubclaimRole.CO_LEADER));
        } else if(lines[1].equalsIgnoreCase(this.settings.captainsOnly())) {
            this.checkBreak(event, player, false, role.isAtLeast(SubclaimRole.CAPTAIN));
        } else {
            this.checkBreak(event, player, false, role.isAtLeast(SubclaimRole.CAPTAIN));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        InventoryHolder holder = event.getSource().getHolder();
        Location location;

        if(holder instanceof Chest) {
            location = ((Chest) holder).getLocation();
        } else if(holder instanceof DoubleChest) {
            location = ((DoubleChest) holder).getLocation();
        } else {
            return;
        }

        Inventory destination = event.getDestination();
        if(destination.getType() != InventoryType.HOPPER) return;

        if(this.getSubclaim(location.getBlock()) != null) {
            event.setCancelled(true);
        }
    }
}
