package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffCustomTimers;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffCustomTimers implements StaffCustomTimers {

    public final List<String> trace = new ArrayList<>();
    public CommandSender listedBy;
    public boolean cancelResult;
    public String cancelledName;
    public CommandSender activatedBy;
    public String[] activatedArgs;
    public int activatedDuration;

    @Override
    public void listActiveTimers(CommandSender sender) {
        this.trace.add("list");
        this.listedBy = sender;
    }

    @Override
    public boolean cancel(CommandSender sender, String name) {
        this.trace.add("cancel:" + name);
        this.cancelledName = name;
        return this.cancelResult;
    }

    @Override
    public void activate(CommandSender sender, String[] args, int duration) {
        this.trace.add("activate:" + duration);
        this.activatedBy = sender;
        this.activatedArgs = args;
        this.activatedDuration = duration;
    }
}
