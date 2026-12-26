package me.qiooip.lazarus.lunarclient.task;

import me.qiooip.lazarus.modules.lunarclient.bukkit.LunarTeamViewService;

import java.util.Objects;

public class TeamViewTask {

    private final LunarTeamViewService service;

    public TeamViewTask(LunarTeamViewService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    public void cancel() {
        this.service.cancel();
    }

    public void run() {
        this.service.run();
    }
}
