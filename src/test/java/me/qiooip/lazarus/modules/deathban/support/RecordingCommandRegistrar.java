package me.qiooip.lazarus.modules.deathban.support;

import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import me.qiooip.lazarus.platform.bukkit.commands.CommandRegistrar;

import java.util.ArrayList;
import java.util.List;

public final class RecordingCommandRegistrar implements CommandRegistrar {

    public final List<Registration> registrations = new ArrayList<>();
    public String failOnName;

    @Override
    public void register(String name, List<String> aliases, CommandHandler handler) {
        this.registrations.add(new Registration(name, new ArrayList<>(aliases), handler));
        if(name.equals(this.failOnName)) {
            throw new IllegalStateException("register failed");
        }
    }

    public static final class Registration {

        public final String name;
        public final List<String> aliases;
        public final CommandHandler handler;

        private Registration(String name, List<String> aliases, CommandHandler handler) {
            this.name = name;
            this.aliases = aliases;
            this.handler = handler;
        }
    }
}
