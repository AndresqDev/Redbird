package me.qiooip.lazarus.modules.topcommands.support;

import org.bukkit.command.ConsoleCommandSender;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestConsoleSender {

    private final String name;
    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private final ConsoleCommandSender sender;
    private boolean op;

    public TestConsoleSender() {
        this("Console");
    }

    public TestConsoleSender(String name) {
        this.name = name;
        this.sender = mock(ConsoleCommandSender.class);
        when(this.sender.getName()).thenReturn(this.name);
        when(this.sender.hasPermission(anyString())).thenAnswer(invocation ->
            this.op || this.permissions.contains(invocation.getArgument(0)));
        when(this.sender.isOp()).thenAnswer(invocation -> this.op);
        doAnswer(invocation -> {
            String line = invocation.getArgument(0);
            if(line != null) {
                this.messages.add(line);
            }
            return null;
        }).when(this.sender).sendMessage(anyString());
        doAnswer(invocation -> {
            String[] lines = invocation.getArgument(0);
            if(lines != null) {
                for(String line : lines) {
                    this.messages.add(line);
                }
            }
            return null;
        }).when(this.sender).sendMessage(any(String[].class));
    }

    public TestConsoleSender permission(String permission) {
        this.permissions.add(permission);
        return this;
    }

    public TestConsoleSender op() {
        this.op = true;
        return this;
    }

    public ConsoleCommandSender asSender() {
        return this.sender;
    }

    public List<String> messages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }
}
