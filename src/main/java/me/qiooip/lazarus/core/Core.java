package me.qiooip.lazarus.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Core {

    private final Logger logger;
    private final Deque<Module> pending = new ArrayDeque<>();
    private final Deque<Module> active = new ArrayDeque<>();
    private boolean stopped;

    public Core(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public void register(Module module) {
        Objects.requireNonNull(module, "module");
        if (this.stopped) {
            throw new IllegalStateException("Core has been stopped");
        }
        if (this.pending.contains(module) || this.active.contains(module)) {
            throw new IllegalArgumentException("Module already registered: " + module.name());
        }
        this.pending.addLast(module);
    }

    public void start() {
        if (this.stopped) {
            throw new IllegalStateException("Core has been stopped");
        }
        try {
            while (!this.pending.isEmpty()) {
                Module module = this.pending.removeFirst();
                this.active.push(module);
                module.start();
            }
        } catch (RuntimeException | LinkageError error) {
            this.stopped = true;
            this.stopActiveModules();
            throw error;
        }
    }

    public void stop(String moduleName) {
        if (this.stopped) {
            return;
        }
        Module target = null;
        Iterator<Module> iterator = this.active.iterator();
        while (iterator.hasNext()) {
            Module module = iterator.next();
            if (Objects.equals(module.name(), moduleName)) {
                target = module;
                iterator.remove();
                break;
            }
        }
        if (target != null) {
            this.stopModule(target);
        }
    }

    public void stop() {
        if (this.stopped && this.active.isEmpty()) {
            this.pending.clear();
            return;
        }
        this.stopActiveModules();
        this.pending.clear();
        this.stopped = true;
    }

    private void stopActiveModules() {
        while (!this.active.isEmpty()) {
            this.stopModule(this.active.pop());
        }
        this.pending.clear();
    }

    private void stopModule(Module module) {
        try {
            module.stop();
        } catch (RuntimeException | LinkageError error) {
            this.logger.log(Level.SEVERE, "Failed to stop module " + module.name(), error);
        }
    }
}
