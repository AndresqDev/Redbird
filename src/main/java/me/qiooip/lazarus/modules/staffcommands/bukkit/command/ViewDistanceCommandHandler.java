package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.api.StaffMessages;
import me.qiooip.lazarus.modules.staffcommands.api.StaffScheduler;
import me.qiooip.lazarus.modules.staffcommands.api.StaffServer;
import me.qiooip.lazarus.modules.staffcommands.api.StaffTask;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ViewDistanceCommandHandler extends StaffCommand {

    private final StaffServer server;
    private final StaffScheduler scheduler;
    private final StaffFormatting formatting;
    private boolean running;

    public ViewDistanceCommandHandler(
        StaffMessages messages,
        StaffServer server,
        StaffScheduler scheduler,
        StaffFormatting formatting
    ) {
        super(messages, "lazarus.viewdistance", false);
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.formatting = Objects.requireNonNull(formatting, "formatting");
    }

    @Override
    protected void executeCommand(CommandSender sender, String[] args) {
        if(args.length == 0) {
            for(String line : this.messages.viewDistanceUsage()) {
                sender.sendMessage(line.replace("<chunks>", String.valueOf(this.server.viewDistance())));
            }
            return;
        }

        if(!this.formatting.isInteger(args[0])) {
            sender.sendMessage(this.messages.prefix() + this.messages.commandsInvalidNumber());
            return;
        }

        if(this.running) {
            sender.sendMessage(this.messages.prefix() + this.messages.viewDistanceAlreadyRunning());
            return;
        }

        new ChangeDistanceTask(Math.abs(Integer.parseInt(args[0])), sender);

        for(String line : this.messages.viewDistanceStarted()) {
            sender.sendMessage(line.replace("<seconds>", String.valueOf(this.server.onlinePlayers().size() / 20)));
        }
    }

    private final class ChangeDistanceTask implements Runnable {

        private final List<UUID> players;
        private final int viewDistance;
        private final CommandSender sender;
        private StaffTask task;

        private ChangeDistanceTask(int viewDistance, CommandSender sender) {
            this.viewDistance = viewDistance;
            this.sender = sender;

            ViewDistanceCommandHandler.this.server.setServerViewDistance(viewDistance);
            this.players = ViewDistanceCommandHandler.this.server.onlinePlayers().stream()
                .map(Player::getUniqueId).collect(Collectors.toList());

            ViewDistanceCommandHandler.this.running = true;

            this.task = ViewDistanceCommandHandler.this.scheduler.runTimer(0L, 1L, this);
        }

        @Override
        public void run() {
            if(this.players.isEmpty()) {
                this.task.cancel();
                this.sender.sendMessage(ViewDistanceCommandHandler.this.messages.prefix()
                    + ViewDistanceCommandHandler.this.messages.viewDistanceFinished());
                ViewDistanceCommandHandler.this.running = false;
                return;
            }

            Player player = ViewDistanceCommandHandler.this.server.getPlayer(this.players.get(0));
            if(player != null) {
                ViewDistanceCommandHandler.this.server.setPlayerViewDistance(player, this.viewDistance);
            }

            this.players.remove(0);
        }
    }
}
