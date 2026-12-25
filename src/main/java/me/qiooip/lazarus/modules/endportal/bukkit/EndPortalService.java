package me.qiooip.lazarus.modules.endportal.bukkit;

import me.qiooip.lazarus.modules.endportal.api.EndPortalApi;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessage;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessages;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelection;
import me.qiooip.lazarus.modules.endportal.api.EndPortalSelections;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Objects;

public final class EndPortalService implements EndPortalApi {

    private final EndPortalMessages messages;
    private final EndPortalSelections selections;

    public EndPortalService(EndPortalMessages messages, EndPortalSelections selections) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.selections = Objects.requireNonNull(selections, "selections");
    }

    @Override
    public void startSelection(Player player) {
        this.selections.toggleSelection(player, this::checkSelection);
    }

    boolean checkSelection(EndPortalSelection selection, Player player, Block block) {
        if(block.getType() != Material.ENDER_PORTAL_FRAME) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                EndPortalMessage.NOT_END_PORTAL_FRAME));
            return false;
        }

        if(!selection.areBothPositionsSet()) return true;

        Location posOne = selection.positionOne();
        Location posTwo = selection.positionTwo();

        if(posOne.getBlockY() != posTwo.getBlockY()) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                EndPortalMessage.WRONG_ELEVATION));
            return false;
        }

        if((selectionSize(posOne.getBlockX(), posTwo.getBlockX()) < 2
            || selectionSize(posOne.getBlockX(), posTwo.getBlockX()) > 4)
            || (selectionSize(posOne.getBlockZ(), posTwo.getBlockZ()) < 2
            || selectionSize(posOne.getBlockZ(), posTwo.getBlockZ()) > 4)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                EndPortalMessage.SELECTION_TOO_BIG_OR_SMALL));
            return false;
        }

        int minX = Math.min(posOne.getBlockX(), posTwo.getBlockX());
        int minZ = Math.min(posOne.getBlockZ(), posTwo.getBlockZ());
        int maxX = Math.max(posOne.getBlockX(), posTwo.getBlockX());
        int maxZ = Math.max(posOne.getBlockZ(), posTwo.getBlockZ());
        int y = posOne.getBlockY();
        World world = posOne.getWorld();

        for(int x = minX; x <= maxX; x++) {
            for(int z = minZ; z <= maxZ; z++) {
                Block newBlock = world.getBlockAt(x, y, z);
                if(newBlock.getType() != Material.ENDER_PORTAL_FRAME) {
                    newBlock.setType(Material.ENDER_PORTAL);
                }
            }
        }

        this.selections.removeSelection(player);
        return true;
    }

    private static int selectionSize(int first, int second) {
        return Math.abs(first - second);
    }
}
