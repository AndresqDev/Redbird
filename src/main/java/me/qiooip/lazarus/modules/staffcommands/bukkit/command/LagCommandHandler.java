package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffClock;
import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMemory;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import org.bukkit.World;
import org.bukkit.command.CommandSender;

import java.util.Objects;
import java.util.StringJoiner;

public final class LagCommandHandler extends StaffCommand {

    private final StaffServer server;
    private final StaffClock clock;
    private final StaffMemory memory;
    private final StaffFormatting formatting;

    public LagCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffClock clock,
        StaffMemory memory,
        StaffFormatting formatting
    ) {
        super(messages, "lazarus.lag", false);
        this.server = Objects.requireNonNull(server, "server");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.memory = Objects.requireNonNull(memory, "memory");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        double tps = this.server.currentTps();
        this.sendTpsInfo(sender, tps);
    }

    private void sendTpsInfo(CommandSender sender, double tps) {
        tps = Math.min(tps, 20.0);

        StringJoiner joiner = new StringJoiner("\n");

        for(World world : this.server.worlds()) {
            joiner.add(this.messages.lagWorldFormat()
                .replace("<world>", world.getName())
                .replace("<loaded_chunks>", String.valueOf(world.getLoadedChunks().length))
                .replace("<entities>", String.valueOf(world.getEntities().size())));
        }

        double finalTps = tps;

        String uptime = this.formatting.formatDurationWords(this.clock.currentTimeMillis() - this.clock.startTime());

        for(String line : this.messages.lagMessage()) {
            sender.sendMessage(line
                .replace("<tps>", this.formatTps(finalTps))
                .replace("<uptime>", uptime)
                .replace("<max_memory>", String.valueOf(this.memory.maxMemoryMb()))
                .replace("<allocated_memory>", String.valueOf(this.memory.allocatedMemoryMb()))
                .replace("<free_memory>", String.valueOf(this.memory.freeMemoryMb()))
                .replace("<worlds>", joiner.toString()));
        }
    }

    private String formatTps(double tps) {
        return String.valueOf((double) Math.round(tps * 100d) / 100d);
    }
}
