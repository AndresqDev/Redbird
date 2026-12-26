package me.qiooip.lazarus.modules.staffcommands.support;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestSender {

    private final List<String> messages = new ArrayList<>();
    private final Set<String> permissions = new HashSet<>();
    private final String name;
    private final UUID uuid;
    private final CommandSender sender;
    private final Player player;

    private TestSender(String name, CommandSender sender, Player player, String[] permissions) {
        this.name = name;
        this.uuid = UUID.nameUUIDFromBytes(("staffcommands:" + name).getBytes());
        this.sender = sender;
        this.player = player;
        this.permissions.addAll(Arrays.asList(permissions));
    }

    public static TestSender player(String name, String... permissions) {
        Player player = mock(Player.class);
        TestSender handle = new TestSender(name, player, player, permissions);
        when(player.getName()).thenReturn(name);
        when(player.getUniqueId()).thenReturn(handle.uuid);
        when(player.hasPermission(anyString()))
            .thenAnswer(invocation -> handle.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            handle.messages.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(anyString());
        doAnswer(invocation -> {
            handle.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(player).sendMessage(any(String[].class));
        return handle;
    }

    public static TestSender console(String... permissions) {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        TestSender handle = new TestSender("Console", console, null, permissions);
        when(console.getName()).thenReturn("Console");
        when(console.hasPermission(anyString()))
            .thenAnswer(invocation -> handle.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            handle.messages.add(invocation.getArgument(0));
            return null;
        }).when(console).sendMessage(anyString());
        doAnswer(invocation -> {
            handle.messages.addAll(Arrays.asList((String[]) invocation.getArgument(0)));
            return null;
        }).when(console).sendMessage(any(String[].class));
        return handle;
    }

    public CommandSender sender() {
        return this.sender;
    }

    public Player player() {
        if(this.player == null) throw new IllegalStateException("Sender is not a player");
        return this.player;
    }

    public String name() {
        return this.name;
    }

    public UUID uuid() {
        return this.uuid;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
