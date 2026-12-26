package me.qiooip.lazarus.modules.display.nms;

import me.qiooip.lazarus.modules.display.api.DisplayClient;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.domain.TabLineSplitter;
import me.qiooip.lazarus.tab.PlayerTab;
import net.minecraft.server.v1_7_R4.PacketPlayOutPlayerInfo;
import net.minecraft.util.com.mojang.authlib.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_7_R4.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerTab_1_7 extends ScoreboardBase_1_7 implements PlayerTab {

    private final DisplayFormatting formatting;
    private final DisplayClient client;
    private final DisplayServer server;

    private int clientVersion;
    private List<GameProfile> gameProfiles;

    private String[] teamNames;
    private String[] contents;

    public PlayerTab_1_7(Player player, DisplayFormatting formatting, DisplayClient client, DisplayServer server) {
        this(player, ScoreboardBase_1_7.playerScoreboard(player), formatting, client, server);
    }

    public PlayerTab_1_7(Player player, Scoreboard scoreboard, DisplayFormatting formatting,
                         DisplayClient client, DisplayServer server) {
        this(player, scoreboard, null, formatting, client, server);
    }

    public PlayerTab_1_7(Player player, Scoreboard scoreboard, PacketSink sink,
                         DisplayFormatting formatting, DisplayClient client, DisplayServer server) {
        super(player, scoreboard, sink);

        this.formatting = formatting;
        this.client = client;
        this.server = server;
        this.setup(player);
    }

    @Override
    public void unregister() {
        if(this.clientVersion >= 47) {
            for(GameProfile gameProfile : this.gameProfiles) {
                this.removePlayerInfo(gameProfile);
            }
        }
    }

    @Override
    public Player getPlayer() {
        return this.player;
    }

    public int getClientVersion() {
        return this.clientVersion;
    }

    private void setup(Player player) {
        this.clientVersion = this.client.clientVersion(player);

        this.teamNames = new String[80];
        this.contents = new String[80];

        if(this.clientVersion >= 47) {
            this.gameProfiles = new ArrayList<>();
            for(int i = 1; i <= 80; i++) {
                this.setupTabEntry(i);
            }
        } else {
            this.removePlayersFromTab(player);

            for(int y = 1; y <= 20; y++) {
                for(int x = 0; x < 3; x++) {
                    this.setupTabEntry((x * 20) + y);
                }
            }
        }
    }

    @Override
    public void set(int index, String line) {
        line = this.formatting.translate(line);

        int reduced = index - 1;

        if(this.contents[reduced] != null && this.contents[reduced].equals(line)) return;
        if(index > 60 && this.clientVersion < 47) return;

        Team team = this.getTeam(this.teamNames[reduced]);
        TabLineSplitter.Split split = TabLineSplitter.split(line, ChatColor::getLastColors);

        this.updateTeam(team.getName(), split.getPrefix(), split.getSuffix());
        this.contents[reduced] = line;
    }

    private void setupTabEntry(int index) {
        String teamName = this.getTeamName(index);
        this.teamNames[index - 1] = teamName;

        GameProfile profile = new GameProfile(UUID.randomUUID(), teamName);

        if(this.clientVersion >= 47) {
            this.gameProfiles.add(profile);

            profile.getProperties().removeAll("textures");
            profile.getProperties().put("textures", TabReflection_1_7.BLANK_SKIN);
        }

        this.createPlayerInfo(profile);
        this.getTeam(teamName).addEntry(teamName);
    }

    private Team getTeam(String name) {
        synchronized(this.scoreboard) {
            Team team = this.scoreboard.getTeam(name);
            return (team == null) ? this.scoreboard.registerNewTeam(name) : team;
        }
    }

    private String getTeamName(int index) {
        ChatColor[] colors = ChatColor.values();
        return colors[index / 10].toString() + colors[index % 10].toString() + ChatColor.RESET;
    }

    private void removePlayersFromTab(Player cplayer) {
        for(Player online : this.server.onlinePlayers()) {
            this.sendPacket(PacketPlayOutPlayerInfo.removePlayer(((CraftPlayer) online).getHandle()));
        }
    }
}
