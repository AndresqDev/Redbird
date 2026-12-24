package me.qiooip.lazarus.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreTest {

    @Test
    void startsModulesInRegistrationOrderAndStopsThemInReverse() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new RecordingModule("alpha", calls));
        core.register(new RecordingModule("beta", calls));
        core.register(new RecordingModule("gamma", calls));

        core.start();
        core.stop();

        assertEquals(Arrays.asList(
            "start:alpha", "start:beta", "start:gamma",
            "stop:gamma", "stop:beta", "stop:alpha"
        ), calls);
    }

    @Test
    void failingStartStopsTheFailingModuleAndPreviousModulesInReverse() {
        List<String> calls = new ArrayList<>();
        RecordingModule alpha = new RecordingModule("alpha", calls);
        RecordingModule beta = new RecordingModule("beta", calls).failOnStart(new IllegalStateException("boom"));
        RecordingModule gamma = new RecordingModule("gamma", calls);
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(alpha);
        core.register(beta);
        core.register(gamma);

        IllegalStateException error = assertThrows(IllegalStateException.class, core::start);

        assertEquals("boom", error.getMessage());
        assertEquals(Arrays.asList("start:alpha", "start:beta", "stop:beta", "stop:alpha"), calls);
        assertTrue(alpha.stopped);
        assertTrue(beta.stopped);
        assertFalse(gamma.started);
        assertFalse(gamma.stopped);
    }

    @Test
    void linkageErrorDuringStartRollsBackAndIsRethrown() {
        List<String> calls = new ArrayList<>();
        RecordingModule alpha = new RecordingModule("alpha", calls);
        RecordingModule beta = new RecordingModule("beta", calls).failOnStartError(new LinkageError("missing class"));
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(alpha);
        core.register(beta);

        LinkageError error = assertThrows(LinkageError.class, core::start);

        assertEquals("missing class", error.getMessage());
        assertEquals(Arrays.asList("start:alpha", "start:beta", "stop:beta", "stop:alpha"), calls);
    }

    @Test
    void stopFailuresAreIsolatedAndEveryModuleIsStillStopped() {
        List<String> calls = new ArrayList<>();
        RecordingModule alpha = new RecordingModule("alpha", calls);
        RecordingModule beta = new RecordingModule("beta", calls).failOnStop(new LinkageError("stop beta"));
        RecordingModule gamma = new RecordingModule("gamma", calls).failOnStop(new RuntimeException("stop gamma"));
        List<String> logs = new ArrayList<>();
        Logger logger = capturingLogger(logs);
        Core core = new Core(logger);
        core.register(alpha);
        core.register(beta);
        core.register(gamma);
        core.start();

        core.stop();

        assertEquals(Arrays.asList(
            "start:alpha", "start:beta", "start:gamma",
            "stop:gamma", "stop:beta", "stop:alpha"
        ), calls);
        assertEquals(2, logs.size());
        assertTrue(logs.get(0).contains("Failed to stop module gamma"));
        assertTrue(logs.get(1).contains("Failed to stop module beta"));
    }

    @Test
    void stopOnFreshCoreDiscardsPendingModules() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new RecordingModule("alpha", calls));

        core.stop();

        assertTrue(calls.isEmpty());
        assertThrows(IllegalStateException.class, core::start);
    }

    @Test
    void stopIsIdempotentAfterShutdown() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new RecordingModule("alpha", calls));
        core.start();

        core.stop();
        core.stop();

        assertEquals(Arrays.asList("start:alpha", "stop:alpha"), calls);
    }

    @Test
    void modulesCanBeRegisteredAndStartedInStages() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new RecordingModule("profiles", calls));
        core.start();
        core.register(new RecordingModule("kits", calls));
        core.register(new RecordingModule("holograms", calls));
        core.start();
        core.start();
        core.stop();

        assertEquals(Arrays.asList(
            "start:profiles", "start:kits", "start:holograms",
            "stop:holograms", "stop:kits", "stop:profiles"
        ), calls);
    }

    @Test
    void stopByNameStopsOnlyThatModuleAndLaterStopPreservesReverseOrder() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new RecordingModule("profiles", calls));
        core.register(new RecordingModule("kits", calls));
        core.register(new RecordingModule("hud", calls));
        core.start();

        core.stop("kits");
        core.stop("missing");
        core.stop();

        assertEquals(Arrays.asList(
            "start:profiles", "start:kits", "start:hud",
            "stop:kits", "stop:hud", "stop:profiles"
        ), calls);
    }

    @Test
    void stopByNameLogsFailureWithoutThrowing() {
        List<String> calls = new ArrayList<>();
        List<String> logs = new ArrayList<>();
        Core core = new Core(capturingLogger(logs));
        core.register(new RecordingModule("profiles", calls));
        core.register(new RecordingModule("kits", calls).failOnStop(new IllegalStateException("boom")));
        core.start();

        core.stop("kits");
        core.stop();

        assertEquals(Arrays.asList("start:profiles", "start:kits", "stop:kits", "stop:profiles"), calls);
        assertEquals(1, logs.size());
        assertTrue(logs.get(0).contains("Failed to stop module kits"));
    }

    @Test
    void duplicateModuleRegistrationIsRejected() {
        Core core = new Core(Logger.getAnonymousLogger());
        RecordingModule module = new RecordingModule("alpha", new ArrayList<>());
        core.register(module);

        assertThrows(IllegalArgumentException.class, () -> core.register(module));

        core.start();
        assertThrows(IllegalArgumentException.class, () -> core.register(module));
    }

    @Test
    void modulesCannotBeRegisteredOrStartedAfterStop() {
        Core stopped = new Core(Logger.getAnonymousLogger());
        stopped.stop();
        assertThrows(IllegalStateException.class, () -> stopped.register(new RecordingModule("late", new ArrayList<>())));
        assertThrows(IllegalStateException.class, stopped::start);
    }

    @Test
    void failedStagedStartRollsBackEarlierStagesAndPermanentlyStopsCore() {
        List<String> calls = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new RecordingModule("profiles", calls));
        core.start();
        core.register(new RecordingModule("kits", calls).failOnStart(new IllegalStateException("boom")));

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(Arrays.asList("start:profiles", "start:kits", "stop:kits", "stop:profiles"), calls);
        assertThrows(IllegalStateException.class, () -> core.register(new RecordingModule("late", calls)));
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:kits", "stop:kits", "stop:profiles"), calls);
    }

    @Test
    void registerRejectsNullModules() {
        Core core = new Core(Logger.getAnonymousLogger());

        assertThrows(NullPointerException.class, () -> core.register(null));
    }

    @Test
    void constructorRejectsNullLogger() {
        assertThrows(NullPointerException.class, () -> new Core(null));
    }

    private static Logger capturingLogger(List<String> messages) {
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.ALL);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                messages.add(record.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        return logger;
    }

    private static final class RecordingModule implements Module {

        private final String name;
        private final List<String> calls;
        private RuntimeException startFailure;
        private LinkageError startError;
        private RuntimeException stopFailure;
        private LinkageError stopError;
        private boolean started;
        private boolean stopped;

        private RecordingModule(String name, List<String> calls) {
            this.name = name;
            this.calls = calls;
        }

        private RecordingModule failOnStart(RuntimeException failure) {
            this.startFailure = failure;
            return this;
        }

        private RecordingModule failOnStartError(LinkageError failure) {
            this.startError = failure;
            return this;
        }

        private RecordingModule failOnStop(RuntimeException failure) {
            this.stopFailure = failure;
            return this;
        }

        private RecordingModule failOnStop(LinkageError failure) {
            this.stopError = failure;
            return this;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.calls.add("start:" + this.name);
            this.started = true;
            if (this.startFailure != null) {
                throw this.startFailure;
            }
            if (this.startError != null) {
                throw this.startError;
            }
        }

        @Override
        public void stop() {
            this.calls.add("stop:" + this.name);
            this.stopped = true;
            if (this.stopFailure != null) {
                throw this.stopFailure;
            }
            if (this.stopError != null) {
                throw this.stopError;
            }
        }
    }
}
