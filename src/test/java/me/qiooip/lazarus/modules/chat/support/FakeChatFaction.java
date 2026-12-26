package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatFaction;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeChatFaction implements ChatFaction {

    public String name = "Team";
    public final Map<CommandSender, String> names = new HashMap<>();
    public final List<CommandSender> requests = new ArrayList<>();

    @Override
    public String name(CommandSender sender) {
        this.requests.add(sender);
        return this.names.containsKey(sender) ? this.names.get(sender) : this.name;
    }
}
