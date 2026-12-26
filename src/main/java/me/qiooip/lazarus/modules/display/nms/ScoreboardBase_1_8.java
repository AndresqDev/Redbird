package me.qiooip.lazarus.modules.display.nms;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardScore;
import net.minecraft.server.v1_8_R3.ScoreboardServer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.scoreboard.CraftScoreboard;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

import java.lang.reflect.Constructor;

public class ScoreboardBase_1_8 {

    protected Player player;

    protected final Scoreboard scoreboard;
    protected final net.minecraft.server.v1_8_R3.Scoreboard nmsScoreboard;
    private final PacketSink sink;

    public ScoreboardBase_1_8(Player player, Scoreboard scoreboard) {
        this(player, scoreboard, null);
    }

    public ScoreboardBase_1_8(Player player, Scoreboard scoreboard, PacketSink sink) {
        this.player = player;
        this.scoreboard = scoreboard;
        this.nmsScoreboard = ((CraftScoreboard) scoreboard).getHandle();
        this.sink = sink;
    }

    public static Scoreboard playerScoreboard(Player player) {
        return player.getScoreboard() == Bukkit.getScoreboardManager().getMainScoreboard()
            ? newScoreboard() : player.getScoreboard();
    }

    private static Scoreboard newScoreboard() {
        net.minecraft.server.v1_8_R3.MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();

        try {
            Constructor<?> constructor = CraftScoreboard.class.getDeclaredConstructor(net.minecraft.server.v1_8_R3.Scoreboard.class);
            constructor.setAccessible(true);

            return (Scoreboard) constructor.newInstance(new ScoreboardServer(server));
        } catch(NoSuchMethodException | InstantiationException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
            e.printStackTrace();
        }

        return Bukkit.getScoreboardManager().getMainScoreboard();
    }

    protected void updateTeam(String name, String prefix, String suffix) {
        this.sendPacket(ScoreboardReflection_1_8.PacketPlayOutScoreboardTeamWrapper.updateTeam(name, prefix, suffix));
    }

    protected void setScore(String entry, int value) {
        this.sendPacket(ScoreboardReflection_1_8.PacketPlayOutScoreboardScoreWrapper.createNewScore(entry, value));
    }

    protected void resetScore(String score) {
        this.sendPacket(new PacketPlayOutScoreboardScore(score));
    }

    protected void createPlayerInfo(GameProfile gameProfile) {
        this.sendPacket(TabReflection_1_8.PacketPlayOutPlayerInfoWrapper.newAddPacket(gameProfile));
    }

    protected void updateDisplayName(GameProfile gameProfile, String displayName) {
        this.sendPacket(TabReflection_1_8.PacketPlayOutPlayerInfoWrapper.updateDisplayName(gameProfile, displayName));
    }

    protected void removePlayerInfo(GameProfile gameProfile) {
        this.sendPacket(TabReflection_1_8.PacketPlayOutPlayerInfoWrapper.newRemovePacket(gameProfile));
    }

    protected void sendPacket(Packet<?> packet) {
        if(this.sink != null) {
            this.sink.send(packet);
            return;
        }

        if(this.player == null) return;

        ((CraftPlayer) this.player).getHandle().playerConnection.sendPacket(packet);
    }
}
