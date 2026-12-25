package me.qiooip.lazarus.modules.leaderboard.support;

import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TestConsoleSender implements ConsoleCommandSender {

    private final Set<String> permissions = new HashSet<>();
    private final List<String> messages = new ArrayList<>();
    private boolean op;

    public TestConsoleSender(String... permissions) {
        Collections.addAll(this.permissions, permissions);
    }

    public List<String> getMessages() {
        return this.messages;
    }

    public void clearMessages() {
        this.messages.clear();
    }

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }

    @Override
    public void sendMessage(String[] messages) {
        this.messages.addAll(Arrays.asList(messages));
    }

    @Override
    public Server getServer() {
        return null;
    }

    @Override
    public String getName() {
        return "Console";
    }

    @Override
    public boolean isPermissionSet(String name) {
        return this.permissions.contains(name);
    }

    @Override
    public boolean isPermissionSet(Permission perm) {
        return this.permissions.contains(perm.getName());
    }

    @Override
    public boolean hasPermission(String name) {
        return this.permissions.contains(name);
    }

    @Override
    public boolean hasPermission(Permission perm) {
        return this.permissions.contains(perm.getName());
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value) {
        return null;
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin) {
        return null;
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value, int ticks) {
        return null;
    }

    @Override
    public PermissionAttachment addAttachment(Plugin plugin, int ticks) {
        return null;
    }

    @Override
    public void removeAttachment(PermissionAttachment attachment) {
    }

    @Override
    public void recalculatePermissions() {
    }

    @Override
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return Collections.emptySet();
    }

    @Override
    public boolean isOp() {
        return this.op;
    }

    @Override
    public void setOp(boolean value) {
        this.op = value;
    }

    @Override
    public boolean isConversing() {
        return false;
    }

    @Override
    public void acceptConversationInput(String input) {
    }

    @Override
    public boolean beginConversation(Conversation conversation) {
        return false;
    }

    @Override
    public void abandonConversation(Conversation conversation) {
    }

    @Override
    public void abandonConversation(Conversation conversation, ConversationAbandonedEvent details) {
    }

    @Override
    public void sendRawMessage(String message) {
    }
}
