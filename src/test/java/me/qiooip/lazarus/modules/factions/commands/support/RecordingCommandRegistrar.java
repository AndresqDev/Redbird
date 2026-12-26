package me.qiooip.lazarus.modules.factions.commands.support;

import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class RecordingCommandRegistrar implements CommandRegistrar {

    public final List<Registration> registrations = new ArrayList<>();

    @Override
    public void register(String name, List<String> aliases, CommandHandler handler) {
        this.registrations.add(new Registration(name, new ArrayList<>(aliases), handler));
    }

    public static final class Registration {

        public final String name;
        public final List<String> aliases;
        public final CommandHandler handler;

        public Registration(String name, List<String> aliases, CommandHandler handler) {
            this.name = name;
            this.aliases = aliases;
            this.handler = handler;
        }

        public boolean execute(CommandSender sender, String label, String[] args) {
            return this.handler.execute(sender, label, args);
        }
    }
}
