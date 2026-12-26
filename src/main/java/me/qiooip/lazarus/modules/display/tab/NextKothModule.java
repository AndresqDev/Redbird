package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.modules.display.api.DisplayGames;
import me.qiooip.lazarus.modules.display.api.RunningKothView;
import me.qiooip.lazarus.modules.display.api.TabConfig;
import me.qiooip.lazarus.modules.display.domain.PlaceholderTemplate;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.TabModule;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class NextKothModule extends TabModule {

    private final DisplayGames games;
    private final DisplayFormatting formatting;

    private List<Supplier<String>> noneScheduled;
    private List<NextKothApplyFunction<ScheduledEvent>> scheduled;
    private List<NextKothApplyFunction<RunningKothView>> runningKoth;

    private int oldLinesCount;

    public NextKothModule(TabConfig config, DisplayGames games, DisplayFormatting formatting) {
        this(config.section("NEXT_KOTH_MODULE"), games, formatting);
    }

    private NextKothModule(TabConfig.Section section, DisplayGames games, DisplayFormatting formatting) {
        super(section.getBoolean("ENABLED"), section.getInt("START_SLOT"));

        this.games = games;
        this.formatting = formatting;

        this.noneScheduled = this.loadNoneScheduledFunctions(section);
        this.scheduled = this.loadScheduledFunctions(section);
        this.runningKoth = this.loadRunningKothFunctions(section);
    }

    private List<Supplier<String>> loadNoneScheduledFunctions(TabConfig.Section section) {
        List<String> lines = section.getStringList("NONE_SCHEDULED");
        List<Supplier<String>> functions = new ArrayList<>();

        for(String line : lines) {
            functions.add(() -> line);
        }

        return functions;
    }

    private List<NextKothApplyFunction<ScheduledEvent>> loadScheduledFunctions(TabConfig.Section section) {
        List<String> lines = section.getStringList("SCHEDULED");
        List<NextKothApplyFunction<ScheduledEvent>> functions = new ArrayList<>();

        for(String line : lines) {
            if(line.contains("<startTime>")) {
                functions.add(new NextKothApplyFunction<>(
                    schedule -> this.formatting.formatMillis(schedule.getStartTime() - System.currentTimeMillis()),
                    PlaceholderTemplate.parse(line, "<startTime>"))
                );
            } else if(line.contains("<eventName>")) {
                functions.add(new NextKothApplyFunction<>(
                    ScheduledEvent::getEventName,
                    PlaceholderTemplate.parse(line, "<eventName>"))
                );
            } else {
                functions.add(new NextKothApplyFunction<>(s -> "", s -> line));
            }
        }

        return functions;
    }

    private List<NextKothApplyFunction<RunningKothView>> loadRunningKothFunctions(TabConfig.Section section) {
        List<String> lines = section.getStringList("RUNNING_KOTH");
        List<NextKothApplyFunction<RunningKothView>> functions = new ArrayList<>();

        for(String line : lines) {
            if(line.contains("<capTime>")) {
                functions.add(new NextKothApplyFunction<>(
                    RunningKothView::capTimeLeft,
                    PlaceholderTemplate.parse(line, "<capTime>"))
                );
            } else if(line.contains("<location>")) {
                functions.add(new NextKothApplyFunction<>(
                    koth -> this.formatting.getLocationName(koth.capzoneCenter()),
                    PlaceholderTemplate.parse(line, "<location>"))
                );
            } else if(line.contains("<world>")) {
                functions.add(new NextKothApplyFunction<>(
                    koth -> this.formatting.getWorldName(koth.capzoneCenter()),
                    PlaceholderTemplate.parse(line, "<world>"))
                );
            } else if(line.contains("<kothName>")) {
                functions.add(new NextKothApplyFunction<>(
                    RunningKothView::kothName,
                    PlaceholderTemplate.parse(line, "<kothName>"))
                );
            } else {
                functions.add(new NextKothApplyFunction<>(s -> "", s -> line));
            }
        }

        return functions;
    }

    @Override
    public void apply(PlayerTab tab) {
        int linesCount;
        RunningKothView koth = this.games.firstRunningKoth();

        if(koth != null) {
            linesCount = this.runningKoth.size();

            for(int i = 0; i < linesCount; i++) {
                tab.set(this.startSlot + i, this.runningKoth.get(i).applyLine(koth));
            }
        } else {
            ScheduledEvent nextEvent = this.games.nextScheduledEvent();

            if(nextEvent == null) {
                linesCount = this.noneScheduled.size();

                for(int i = 0; i < linesCount; i++) {
                    tab.set(this.startSlot + i, this.noneScheduled.get(i).get());
                }
            } else {
                linesCount = this.scheduled.size();

                for(int i = 0; i < linesCount; i++) {
                    tab.set(this.startSlot + i, this.scheduled.get(i).applyLine(nextEvent));
                }
            }
        }

        if(linesCount < this.oldLinesCount) {
            for(int i = 0; i < this.oldLinesCount - linesCount; i++) {
                tab.set(this.startSlot + linesCount + i, "");
            }
        }

        this.oldLinesCount = linesCount;
    }

    private static class NextKothApplyFunction<T> {

        private final Function<T, String> parameterSupplier;
        private final Function<String, String> lineFunction;

        private NextKothApplyFunction(Function<T, String> parameterSupplier, Function<String, String> lineFunction) {
            this.parameterSupplier = parameterSupplier;
            this.lineFunction = lineFunction;
        }

        public String applyLine(T parameter) {
            return this.lineFunction.apply(this.parameterSupplier.apply(parameter));
        }
    }
}
