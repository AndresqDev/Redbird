package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class FakeBaseCommandsConsole {

    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final String name;
    private boolean op;
    private final ConsoleCommandSender sender;

    public FakeBaseCommandsConsole() {
        this("Console");
    }

    public FakeBaseCommandsConsole(String name) {
        this.name = name;
        this.sender = mock(ConsoleCommandSender.class);
        when(this.sender.getName()).thenAnswer(invocation -> this.name);
        when(this.sender.hasPermission(anyString())).thenAnswer(invocation ->
            this.permissions.contains(invocation.getArgument(0)) || this.op);
        when(this.sender.isPermissionSet(anyString())).thenAnswer(invocation ->
            this.permissions.contains(invocation.getArgument(0)));
        when(this.sender.isOp()).thenAnswer(invocation -> this.op);
        when(this.sender.toString()).thenReturn("FakeConsole:" + this.name);
        doAnswer(invocation -> {
            this.messages.add(invocation.getArgument(0));
            return null;
        }).when(this.sender).sendMessage(anyString());
        doAnswer(invocation -> {
            this.messages.addAll(Arrays.asList(invocation.getArgument(0)));
            return null;
        }).when(this.sender).sendMessage(any(String[].class));
    }

    public ConsoleCommandSender asConsole() {
        return this.sender;
    }

    public FakeBaseCommandsConsole permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public FakeBaseCommandsConsole op() {
        this.op = true;
        return this;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
