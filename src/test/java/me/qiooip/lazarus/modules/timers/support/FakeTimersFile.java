package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersSection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FakeTimersFile implements TimersFile {

    private final Map<String, Object> root;
    public int saveCalls;
    public int createSectionCalls;

    public FakeTimersFile() {
        this(new LinkedHashMap<>());
    }

    public FakeTimersFile(Map<String, Object> initial) {
        this.root = new LinkedHashMap<>(initial);
    }

    public Map<String, Object> root() {
        return this.root;
    }

    public Object value(String path) {
        return this.root.get(path);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> sectionValues(String name) {
        Object value = this.root.get(name);
        if(!(value instanceof Map)) return null;
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    public void putSection(String name, Map<String, Object> values) {
        this.root.put(name, new LinkedHashMap<>(values));
    }

    public void putValue(String name, Object value) {
        this.root.put(name, value);
    }

    @Override
    public TimersSection section(String name) {
        Object value = this.root.get(name);
        if(!(value instanceof Map)) return null;
        return new FakeSection((Map<String, Object>) value);
    }

    @Override
    @SuppressWarnings("unchecked")
    public TimersSection createSection(String name) {
        this.createSectionCalls++;
        Object value = this.root.get(name);
        if(!(value instanceof Map)) {
            value = new LinkedHashMap<String, Object>();
            this.root.put(name, value);
        }
        return new FakeSection((Map<String, Object>) value);
    }

    @Override
    public int getInt(String path) {
        Object value = this.root.get(path);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    @Override
    public void set(String path, Object value) {
        if(value == null) {
            this.root.remove(path);
        } else {
            this.root.put(path, value);
        }
    }

    @Override
    public void save() {
        this.saveCalls++;
    }

    private static final class FakeSection implements TimersSection {

        private final Map<String, Object> values;

        private FakeSection(Map<String, Object> values) {
            this.values = values;
        }

        @Override
        public List<String> keys() {
            return new ArrayList<>(this.values.keySet());
        }

        @Override
        public long getLong(String key) {
            Object value = this.values.get(key);
            return value instanceof Number ? ((Number) value).longValue() : 0L;
        }

        @Override
        public void set(String key, Object value) {
            if(value == null) {
                this.values.remove(key);
            } else {
                this.values.put(key, value);
            }
        }
    }
}
