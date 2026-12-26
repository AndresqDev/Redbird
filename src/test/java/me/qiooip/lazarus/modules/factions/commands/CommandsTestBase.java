package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public abstract class CommandsTestBase {

    protected CommandsTestSupport support;
    private Map<Object, List<String>> sentMessages;

    @BeforeEach
    void setUpCommandsSupport() {
        this.support = new CommandsTestSupport();
        this.sentMessages = new IdentityHashMap<>();
    }

    @AfterEach
    void closeCommandsSupport() {
        this.support.close();
    }

    protected FactionSubCommand command(String name) {
        return this.support.command(name);
    }

    protected void run(String command, CommandsTestSupport.Actor actor, String... args) {
        this.command(command).execute(actor.sender(), args);
    }

    protected List<String> messagesOf(Object target) {
        return this.sentMessages.computeIfAbsent(target, key -> new ArrayList<>());
    }

    protected PlayerFaction playerFaction(String name) {
        PlayerFaction faction = mock(PlayerFaction.class);
        UUID id = UUID.nameUUIDFromBytes(("Faction:" + name).getBytes(StandardCharsets.UTF_8));
        when(faction.getId()).thenReturn(id);
        when(faction.getName()).thenReturn(name);
        when(faction.getName(any())).thenReturn(name);
        when(faction.getDisplayName(any())).thenReturn(name);
        when(faction.getMembers()).thenReturn(new HashMap<>());
        when(faction.getClaims()).thenReturn(new ArrayList<>());
        when(faction.getAllies()).thenReturn(new ArrayList<>());
        when(faction.getAllyInvitations()).thenReturn(new ArrayList<>());
        when(faction.getPlayerInvitations()).thenReturn(new HashSet<>());
        when(faction.getAlliesAsFactions()).thenReturn(new ArrayList<>());
        when(faction.getFocusingAsFactions()).thenReturn(new ArrayList<>());
        when(faction.getOnlinePlayers()).thenReturn(new ArrayList<>());
        when(faction.getDtrString()).thenReturn("DTR");
        when(faction.getMaxDtrString()).thenReturn("MAXDTR");
        when(faction.getDeathbanString()).thenReturn("DEATHBAN");
        when(faction.getDtrColor()).thenReturn(org.bukkit.ChatColor.GREEN);
        when(faction.setName(any(), anyString(), anyBoolean())).thenReturn(true);
        doAnswer(invocation -> {
            this.messagesOf(faction).add(invocation.getArgument(0));
            return null;
        }).when(faction).sendMessage(anyString());
        this.support.api.putFaction(faction);
        return faction;
    }

    protected SystemFaction systemFaction(String name) {
        SystemFaction faction = new SystemFaction(name);
        this.support.api.putFaction(faction);
        return faction;
    }

    protected FactionPlayer member(PlayerFaction faction, CommandsTestSupport.Actor actor, Role role) {
        FactionPlayer member = mock(FactionPlayer.class);
        final Role[] currentRole = { role };
        when(member.getRole()).thenAnswer(invocation -> currentRole[0]);
        doAnswer(invocation -> {
            currentRole[0] = invocation.getArgument(0);
            return null;
        }).when(member).setRole(any(Role.class));
        when(member.getUuid()).thenReturn(actor.uuid);
        when(member.getName()).thenReturn(actor.name);
        when(member.getPlayer()).thenReturn(actor.player);
        when(member.isOnline()).thenReturn(true);
        when(member.getChatType()).thenReturn(ChatType.PUBLIC);
        doAnswer(invocation -> {
            this.messagesOf(member).add(invocation.getArgument(0));
            return null;
        }).when(member).sendMessage(anyString());
        when(faction.getMember(actor.player)).thenReturn(member);
        when(faction.getMember((OfflinePlayer) actor.player)).thenReturn(member);
        when(faction.getMember(actor.uuid)).thenReturn(member);
        return member;
    }

    protected CommandsTestSupport.Actor playerWithFaction(String playerName, PlayerFaction faction, Role role) {
        CommandsTestSupport.Actor actor = this.support.player(playerName);
        this.support.api.assignPlayer(actor.player, faction);
        if(role != null) this.member(faction, actor, role);
        return actor;
    }
}
