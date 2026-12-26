package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.type.FactionLeaderboardType;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsDeathban;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEconomy;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsEotw;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsKoth;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLog;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsProfiles;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTab;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsVanish;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LegacyFactionsCommandsIntegrations implements FactionsCommandsEconomy,
    FactionsCommandsProfiles, FactionsCommandsDeathban, FactionsCommandsLeaderboards,
    FactionsCommandsKoth, FactionsCommandsTab, FactionsCommandsVanish, FactionsCommandsEotw,
    FactionsCommandsLog {

    @Override
    public int getBalance(Player player) {
        return Lazarus.getInstance().getEconomyManager().getBalance(player);
    }

    @Override
    public void addBalance(Player player, int amount) {
        Lazarus.getInstance().getEconomyManager().addBalance(player, amount);
    }

    @Override
    public void removeBalance(Player player, int amount) {
        Lazarus.getInstance().getEconomyManager().removeBalance(player, amount);
    }

    @Override
    public LivesAccount account(Player player) {
        Userdata data = Lazarus.getInstance().getUserdataManager().getUserdata(player);
        return new LivesAccount() {
            @Override
            public int getLives() {
                return data.getLives();
            }

            @Override
            public void setLives(int lives) {
                data.setLives(lives);
            }
        };
    }

    @Override
    public boolean isDeathBanned(UUID uuid) {
        return Lazarus.getInstance().getDeathbanManager().isDeathBanned(uuid);
    }

    @Override
    public void revivePlayer(UUID uuid) {
        Lazarus.getInstance().getDeathbanManager().revivePlayer(uuid);
    }

    @Override
    public Leaderboard findFactionLeaderboard(String name) {
        FactionLeaderboardType type = FactionLeaderboardType.getByName(name);
        if(type == null) return null;

        return new Leaderboard() {
            @Override
            public String getTitle() {
                return type.getTitle();
            }

            @Override
            public String getLineFormat() {
                return type.getLineFormat();
            }

            @Override
            public boolean isEmpty() {
                return type.getLeaderboard().isEmpty();
            }

            @Override
            public List<Entry> getEntries() {
                List<Entry> entries = new ArrayList<>();
                for(UuidCacheEntry<Integer> entry : type.getLeaderboard()) {
                    entries.add(new Entry(entry.getKey(), entry.getValue()));
                }
                return entries;
            }
        };
    }

    @Override
    public void setupKothColor(String kothName) {
        Lazarus.getInstance().getKothManager().getKoth(kothName).setupKothColor();
    }

    @Override
    public void updateFactionPlayerList(PlayerFaction faction) {
        Lazarus.getInstance().getTabModule().service().updateFactionPlayerList(faction);
    }

    @Override
    public boolean isVanished(Player player) {
        return Lazarus.getInstance().getVanishManager().isVanished(player);
    }

    @Override
    public boolean isActive() {
        return Lazarus.getInstance().getEotwHandler().isActive();
    }

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }
}
