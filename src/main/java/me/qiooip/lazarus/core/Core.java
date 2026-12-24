package me.qiooip.lazarus.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Core {

    private enum State {
        NEW,
        STARTED,
        STOPPED
    }

    private final Logger logger;
    private final Deque<Module> pending = new ArrayDeque<>();
    private final Deque<Module> active = new ArrayDeque<>();
    private State state = State.NEW;

    public Core(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public void register(Module module) {
        Objects.requireNonNull(module, "module");
        if (this.state != State.NEW) {
            throw new IllegalStateException("Modules can only be registered before start");
        }
        this.pending.addLast(module);
    }

    public void start() {
        if (this.state != State.NEW) {
            throw new IllegalStateException("Core has already been started");
        }
        this.state = State.STARTED;
        try {
            while (!this.pending.isEmpty()) {
                Module module = this.pending.removeFirst();
                this.active.push(module);
                module.start();
            }
        } catch (RuntimeException | LinkageError error) {
            this.stopActiveModules();
            this.state = State.STOPPED;
            throw error;
        }
    }

    public void stop() {
        if (this.state == State.NEW) {
            this.pending.clear();
            this.state = State.STOPPED;
            return;
        }
        if (this.state == State.STOPPED) {
            return;
        }
        this.stopActiveModules();
        this.state = State.STOPPED;
    }

    private void stopActiveModules() {
        while (!this.active.isEmpty()) {
            Module module = this.active.pop();
            try {
                module.stop();
            } catch (RuntimeException | LinkageError error) {
                this.logger.log(Level.SEVERE, "Failed to stop module " + module.name(), error);
            }
        }
        this.pending.clear();
    }
}
