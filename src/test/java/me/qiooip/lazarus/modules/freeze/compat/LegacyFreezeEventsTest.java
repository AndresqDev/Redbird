package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeEvents;
import me.qiooip.lazarus.handlers.event.freeze.FreezePlayerEvent;
import me.qiooip.lazarus.handlers.event.freeze.FreezeType;
import me.qiooip.lazarus.handlers.event.freeze.UnfreezePlayerEvent;
import me.qiooip.lazarus.modules.freeze.api.FreezeScope;
import me.qiooip.lazarus.modules.freeze.support.TestBukkitServer;
import me.qiooip.lazarus.modules.freeze.support.TestConsoleSender;
import me.qiooip.lazarus.modules.freeze.support.TestFreezePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

class LegacyFreezeEventsTest {

    @Test
    void eventsUseLegacyTypesSendersTargetsAndCancellation() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestConsoleSender sender = new TestConsoleSender();
            TestFreezePlayer target = new TestFreezePlayer("Target");
            LegacyFreezeEvents events = new LegacyFreezeEvents();

            assertFalse(events.fireFreeze(sender, target.asPlayer(), FreezeScope.PLAYER));
            assertEquals(1, server.events().size());
            FreezePlayerEvent freeze = (FreezePlayerEvent) server.events().get(0);
            assertSame(sender, freeze.getSender());
            assertSame(target.asPlayer(), freeze.getTarget());
            assertEquals(FreezeType.PLAYER, freeze.getType());
            assertFalse(freeze.isCancelled());

            assertFalse(events.fireUnfreeze(sender, target.asPlayer(), FreezeScope.SERVER));
            assertEquals(2, server.events().size());
            UnfreezePlayerEvent unfreeze = (UnfreezePlayerEvent) server.events().get(1);
            assertSame(sender, unfreeze.getSender());
            assertSame(target.asPlayer(), unfreeze.getTarget());
            assertEquals(FreezeType.SERVER, unfreeze.getType());
            assertFalse(unfreeze.isCancelled());

            doAnswer(invocation -> {
                Event event = invocation.getArgument(0);
                server.events().add(event);
                if(event instanceof Cancellable) {
                    ((Cancellable) event).setCancelled(true);
                }
                return event;
            }).when(server.pluginManager()).callEvent(any(Event.class));

            assertTrue(events.fireFreeze(sender, target.asPlayer(), FreezeScope.SERVER));
            FreezePlayerEvent cancelledFreeze = (FreezePlayerEvent) server.events().get(2);
            assertEquals(FreezeType.SERVER, cancelledFreeze.getType());
            assertTrue(events.fireUnfreeze(sender, target.asPlayer(), FreezeScope.PLAYER));
            UnfreezePlayerEvent cancelledUnfreeze = (UnfreezePlayerEvent) server.events().get(3);
            assertEquals(FreezeType.PLAYER, cancelledUnfreeze.getType());
        }
    }
}
