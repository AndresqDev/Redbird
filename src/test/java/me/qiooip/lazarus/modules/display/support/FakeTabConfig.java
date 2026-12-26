package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.TabConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeTabConfig implements TabConfig {

    public final Map<String, List<String>> lists = new HashMap<>();
    public final Map<String, SectionData> sections = new HashMap<>();

    @Override
    public List<String> list(String path) {
        return this.lists.getOrDefault(path, Collections.emptyList());
    }

    @Override
    public Section section(String path) {
        return this.sections.get(path);
    }

    public SectionData sectionData(String path) {
        return this.sections.computeIfAbsent(path, key -> new SectionData());
    }

    public static final class SectionData implements TabConfig.Section {

        public final Map<String, Object> values = new HashMap<>();

        public SectionData putBoolean(String path, boolean value) {
            this.values.put(path, value);
            return this;
        }

        public SectionData putInt(String path, int value) {
            this.values.put(path, value);
            return this;
        }

        public SectionData putString(String path, String value) {
            this.values.put(path, value);
            return this;
        }

        public SectionData putList(String path, List<String> value) {
            this.values.put(path, new ArrayList<>(value));
            return this;
        }

        @Override
        public boolean getBoolean(String path) {
            Object value = this.values.get(path);
            return value instanceof Boolean && (Boolean) value;
        }

        @Override
        public int getInt(String path) {
            Object value = this.values.get(path);
            return value instanceof Number ? ((Number) value).intValue() : 0;
        }

        @Override
        public String getString(String path) {
            Object value = this.values.get(path);
            return value == null ? null : String.valueOf(value);
        }

        @Override
        @SuppressWarnings("unchecked")
        public List<String> getStringList(String path) {
            Object value = this.values.get(path);
            return value == null ? Collections.emptyList() : (List<String>) value;
        }
    }
}
