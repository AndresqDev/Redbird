package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;

public final class BaseCommandsFixture {

    public final FakeBaseCommandsSettings settings = new FakeBaseCommandsSettings();
    public final FakeBaseCommandsMessages messages = new FakeBaseCommandsMessages();
    public final FakeBaseCommandsServer server = new FakeBaseCommandsServer();
    public final FakeBaseCommandsItems items = new FakeBaseCommandsItems();
    public final FakeBaseCommandsNms nms = new FakeBaseCommandsNms();
    public final FakeBaseCommandsProfiles profiles = new FakeBaseCommandsProfiles();
    public final FakeBaseCommandsTimers timers = new FakeBaseCommandsTimers();
    public final FakeBaseCommandsCombatLoggers combatLoggers = new FakeBaseCommandsCombatLoggers();
    public final FakeBaseCommandsEvents events = new FakeBaseCommandsEvents();
    public final FakeBaseCommandsBroadcasts broadcasts = new FakeBaseCommandsBroadcasts();
    public final FakeBaseCommandsAsync async = new FakeBaseCommandsAsync();
    public final FakeBaseCommandsText text = new FakeBaseCommandsText();
    public final FakeBaseCommandsClock clock = new FakeBaseCommandsClock();
    public final FakeBaseCommandsVitals vitals = new FakeBaseCommandsVitals();

    public BaseCommandsContext context() {
        return new BaseCommandsContext(this.settings, this.messages, this.server, this.items,
            this.nms, this.profiles, this.timers, this.combatLoggers, this.events,
            this.broadcasts, this.async, this.text, this.clock, this.vitals);
    }
}
