package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public final class SpawnerCommandHandler extends BaseCommandHandler {

    public SpawnerCommandHandler(BaseCommandsContext context) {
        super(context, "lazarus.spawner", true);
    }

    @Override
    protected void handle(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        if(args.length == 0) {
            player.sendMessage(this.message(BaseCommandMessage.SPAWNER_USAGE));
            return;
        }

        EntityType entityType;
        try {
            entityType = EntityType.valueOf(args[0].toUpperCase());
        } catch(IllegalArgumentException e) {
            player.sendMessage(this.message(BaseCommandMessage.ENTITIES_INVALID_ENTITY,
                "<type>", args[0]));
            return;
        }

        Block block = player.getTargetBlock((HashSet<Byte>) null, 5);

        if(block == null || block.getType() != Material.MOB_SPAWNER) {
            player.sendMessage(this.message(BaseCommandMessage.SPAWNER_MUST_LOOK_AT_SPAWNER));
            return;
        }

        CreatureSpawner spawner = (CreatureSpawner) block.getState();
        spawner.setSpawnedType(entityType);
        spawner.update();

        player.sendMessage(this.message(BaseCommandMessage.SPAWNER_UPDATED_SPAWNER,
            "<type>", entityType.name()));
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String label, String[] args) {
        if(args.length != 1 || !sender.hasPermission("lazarus.spawner")) return null;

        List<String> completions = new ArrayList<>();

        for(EntityType type : EntityType.values()) {
            if(!type.isAlive() || !type.name().startsWith(args[0].toUpperCase())) continue;

            completions.add(type.name());
        }

        Collections.sort(completions);
        return completions;
    }
}
