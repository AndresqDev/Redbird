package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeMountainSelection implements MountainSelection {

    public CreateResult result = new CreateResult(AreaOutcome.CREATED, 1);
    public final List<Player> players = new ArrayList<>();
    public final List<MountainType> types = new ArrayList<>();
    public final List<MountainApi> apis = new ArrayList<>();

    @Override
    public CreateResult createArea(Player player, MountainType type, MountainApi api) {
        this.players.add(player);
        this.types.add(type);
        this.apis.add(api);
        return this.result;
    }
}
