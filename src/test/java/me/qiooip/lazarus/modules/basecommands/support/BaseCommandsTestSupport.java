package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.bukkit.BaseCommandsContext;
import org.junit.jupiter.api.BeforeEach;

import java.util.Collections;

public abstract class BaseCommandsTestSupport {

    protected BaseCommandsFixture fixture;
    protected FakeBaseCommandsWorld world;
    protected FakeBaseCommandsConsole console;

    @BeforeEach
    void setUpBaseCommands() {
        this.fixture = new BaseCommandsFixture();
        this.world = new FakeBaseCommandsWorld("world");
        this.fixture.server.worlds.add(this.world.asWorld());
        this.console = new FakeBaseCommandsConsole();
        this.fixture.clock.now = 10_000L;
    }

    protected BaseCommandsContext context() {
        return this.fixture.context();
    }

    protected FakeBaseCommandsPlayer join(String name) {
        FakeBaseCommandsPlayer player = new FakeBaseCommandsPlayer(name, this.world.asWorld());
        this.fixture.server.players.put(name, player.asPlayer());
        this.fixture.server.online.add(player.asPlayer());
        return player;
    }

    protected FakeBaseCommandsPlayer join(FakeBaseCommandsPlayer player) {
        this.fixture.server.players.put(player.name, player.asPlayer());
        this.fixture.server.online.add(player.asPlayer());
        return player;
    }

    protected static String message(String text) {
        return "P" + text;
    }

    protected static String message(String template, String... replacements) {
        String value = template;
        for(int index = 0; index + 1 < replacements.length; index += 2) {
            value = value.replace(replacements[index], replacements[index + 1]);
        }
        return "P" + value;
    }

    protected void assertSingle(FakeBaseCommandsPlayer player, String expected) {
        org.junit.jupiter.api.Assertions.assertEquals(Collections.singletonList(expected),
            player.messages());
    }
}
