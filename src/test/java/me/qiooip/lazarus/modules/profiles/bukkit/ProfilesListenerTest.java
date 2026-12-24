package me.qiooip.lazarus.modules.profiles.bukkit;

import me.qiooip.lazarus.modules.profiles.storage.ProfileLookup;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileEvents;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileFactory;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileLog;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileMessages;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileStore;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProfilesListenerTest {

    @Test
    void preLoginHandlerUsesLowestPriority() throws NoSuchMethodException {
        Method method = ProfilesListener.class.getMethod("onAsyncPlayerPreLogin", AsyncPlayerPreLoginEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(EventPriority.LOWEST, annotation.priority());
    }

    @Test
    void quitHandlerUsesMonitorPriority() throws NoSuchMethodException {
        Method method = ProfilesListener.class.getMethod("onPlayerQuit", PlayerQuitEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(EventPriority.MONITOR, annotation.priority());
    }

    @Test
    void listenerDelegatesPreLoginLoadAndDisallowMessage() {
        FakeProfileStore store = new FakeProfileStore();
        FakeProfileFactory factory = new FakeProfileFactory();
        FakeProfileEvents events = new FakeProfileEvents();
        FakeProfileMessages messages = new FakeProfileMessages();
        FakeProfileLog log = new FakeProfileLog();
        List<Runnable> async = new ArrayList<>();
        ProfilesService service = new ProfilesService(store, factory, events, messages, log,
            () -> new ArrayList<Player>(), async::add);
        ProfilesListener listener = new ProfilesListener(service);
        UUID missing = UUID.randomUUID();
        UUID broken = UUID.randomUUID();
        store.lookups.put(missing, ProfileLookup.missing());
        store.lookups.put(broken, ProfileLookup.unreadable());
        messages.message = "&cfailed";

        AsyncPlayerPreLoginEvent allowed = new AsyncPlayerPreLoginEvent("Alice", null, missing);
        listener.onAsyncPlayerPreLogin(allowed);

        assertEquals(Result.ALLOWED, allowed.getLoginResult());
        assertSame(factory.lastCreated, service.getUserdata(missing));

        AsyncPlayerPreLoginEvent denied = new AsyncPlayerPreLoginEvent("Bob", null, broken);
        listener.onAsyncPlayerPreLogin(denied);

        assertEquals(Result.KICK_OTHER, denied.getLoginResult());
        assertEquals("&cfailed", denied.getKickMessage());
        assertEquals(1, messages.calls);
    }
}
