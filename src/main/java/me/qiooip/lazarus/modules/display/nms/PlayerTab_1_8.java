package me.qiooip.lazarus.modules.display.nms;

import com.mojang.authlib.GameProfile;
import me.qiooip.lazarus.modules.display.api.DisplayClient;
import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.modules.display.api.DisplayServer;
import me.qiooip.lazarus.modules.display.domain.TabLineSplitter;
import me.qiooip.lazarus.tab.PlayerTab;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerTab_1_8 extends ScoreboardBase_1_8 implements PlayerTab {

    private final DisplayFormatting formatting;
    private final DisplayClient client;
    private final DisplayScheduler scheduler;
    private final DisplayServer server;

    private int clientVersion;
    private GameProfile[] profiles;

    private String[] teamNames;
    private String[] contents;

    public PlayerTab_1_8(Player player, DisplayFormatting formatting, DisplayClient client,
                         DisplayScheduler scheduler, DisplayServer server) {
        this(player, ScoreboardBase_1_8.playerScoreboard(player), formatting, client, scheduler, server);
    }

    public PlayerTab_1_8(Player player, Scoreboard scoreboard, DisplayFormatting formatting,
                         DisplayClient client, DisplayScheduler scheduler, DisplayServer server) {
        this(player, scoreboard, null, formatting, client, scheduler, server);
    }

    public PlayerTab_1_8(Player player, Scoreboard scoreboard, PacketSink sink,
                         DisplayFormatting formatting, DisplayClient client,
                         DisplayScheduler scheduler, DisplayServer server) {
        super(player, scoreboard, sink);

        this.formatting = formatting;
        this.client = client;
        this.scheduler = scheduler;
        this.server = server;
        this.setup(player);
    }

    @Override
    public void unregister() {
        if(this.clientVersion < 47) return;

        for(GameProfile profile : this.profiles) {
            this.removePlayerInfo(profile);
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

        this.profiles = new GameProfile[80];
        this.teamNames = new String[60];

        this.contents = new String[80];

        if(this.clientVersion >= 47) {
            for(int i = 1; i <= 80; i++) {
                this.setupTabEntry(i);
            }
        } else {
            this.removePlayersFromTab(player);

            for(int y = 1; y <= 20; y++) {
                for(int x = 0; x < 3; x++) {
                    this.setupTabEntry_1_7((x * 20) + y);
                }
            }
        }
    }

    @Override
    public void set(int index, String line) {
        line = this.formatting.translate(line);

        int reduced = index - 1;

        if(this.contents[reduced] != null && this.contents[reduced].equals(line)) return;

        if(this.clientVersion >= 47) {
            this.updateDisplayName(this.profiles[reduced], line);
        } else {
            if(index > 60) return;

            Team team = this.getTeam(this.teamNames[reduced]);
            TabLineSplitter.Split split = TabLineSplitter.split(line, ChatColor::getLastColors);

            this.updateTeam(team.getName(), split.getPrefix(), split.getSuffix());
        }

        this.contents[reduced] = line;
    }

    private void setupTabEntry(int index) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), this.getTeamName(index));
        this.profiles[index - 1] = profile;

        profile.getProperties().removeAll("textures");
        profile.getProperties().put("textures", TabReflection_1_8.BLANK_SKIN);

        this.createPlayerInfo(profile);
    }

    private void setupTabEntry_1_7(int index) {
        String teamName = this.getTeamName(index);
        this.teamNames[index-1] = teamName;

        GameProfile profile = new GameProfile(UUID.randomUUID(), teamName);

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
        List<PacketPlayOutPlayerInfo> delayedPackets = new ArrayList<>();

        for(Player online : this.server.onlinePlayers()) {
            this.sendPacket(new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.REMOVE_PLAYER,
                ((CraftPlayer) online).getHandle()));

            delayedPackets.add(new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.ADD_PLAYER,
                ((CraftPlayer) online).getHandle()));
        }

        this.scheduler.asyncLater(() -> {
            for(PacketPlayOutPlayerInfo delayedPacket : delayedPackets) {
                this.sendPacket(delayedPacket);
            }
        }, 5L);
    }
}
