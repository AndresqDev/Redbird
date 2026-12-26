package me.qiooip.lazarus.compat.lazarus;

import com.google.gson.Gson;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.modules.factions.api.FactionsJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public final class LegacyFactionsJsonCodec implements FactionsJsonCodec {

    private final Supplier<Gson> gson;

    public LegacyFactionsJsonCodec() {
        this(() -> Lazarus.getInstance().getGson());
    }

    public LegacyFactionsJsonCodec(Supplier<Gson> gson) {
        this.gson = Objects.requireNonNull(gson, "gson");
    }

    @Override
    public String encodeFactions(Map<UUID, Faction> factions) {
        return this.gson.get().toJson(factions, GsonUtils.FACTION_TYPE);
    }

    @Override
    public Map<UUID, Faction> decodeFactions(String content) {
        return this.gson.get().fromJson(content, GsonUtils.FACTION_TYPE);
    }

    @Override
    public String encodePlayers(Map<UUID, FactionPlayer> players) {
        return this.gson.get().toJson(players, GsonUtils.PLAYER_TYPE);
    }

    @Override
    public Map<UUID, FactionPlayer> decodePlayers(String content) {
        return this.gson.get().fromJson(content, GsonUtils.PLAYER_TYPE);
    }
}
