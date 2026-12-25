package me.qiooip.lazarus.modules.mountain.api;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.UUID;

public interface MountainApi {

    List<MountainData> getMountains();

    MountainData getMountain(int id);

    int createMountain(MountainType type, UUID factionId, Cuboid cuboid);

    void deleteMountain(MountainData mountain);

    String nextRespawnString();

    void listMountains(CommandSender sender);
}
