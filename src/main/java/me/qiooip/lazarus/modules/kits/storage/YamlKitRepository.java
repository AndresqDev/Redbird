package me.qiooip.lazarus.modules.kits.storage;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class YamlKitRepository implements KitRepository {

    private final File file;
    private final Supplier<InputStream> defaultResource;
    private YamlConfiguration configuration;

    public YamlKitRepository(File file, Supplier<InputStream> defaultResource) {
        this.file = Objects.requireNonNull(file, "file");
        this.defaultResource = Objects.requireNonNull(defaultResource, "defaultResource");
    }

    @Override
    public List<KitRecord> load() {
        this.ensureLoaded();

        List<KitRecord> records = new ArrayList<>();

        for (String kitName : this.configuration.getKeys(false)) {
            ConfigurationSection section = this.configuration.getConfigurationSection(kitName);
            records.add(new KitRecord(kitName, section.getString("type"), section.getInt("delay"),
                section.getString("contents"), section.getString("armor")));
        }

        return records;
    }

    @Override
    public void saveAll(List<KitRecord> kits) {
        this.ensureLoaded();

        for (KitRecord kit : kits) {
            ConfigurationSection section = this.configuration.createSection(kit.getName());
            section.set("type", kit.getType());
            section.set("delay", kit.getDelay());
            section.set("contents", kit.getContents());
            section.set("armor", kit.getArmor());
        }

        this.save();
    }

    @Override
    public void remove(String name) {
        this.ensureLoaded();
        this.configuration.set(name, null);
        this.save();
    }

    private void ensureLoaded() {
        if (this.configuration != null) {
            return;
        }

        if (!this.file.exists()) {
            this.copyDefaultResource();
        }

        YamlConfiguration loaded = new YamlConfiguration();
        try {
            loaded.load(this.file);
        } catch (IOException | InvalidConfigurationException error) {
            throw new IllegalStateException("Unable to load kits.yml.", error);
        }

        this.configuration = loaded;
    }

    private void copyDefaultResource() {
        InputStream stream = this.defaultResource.get();
        if (stream == null) {
            throw new IllegalArgumentException("The embedded resource 'kits.yml' cannot be found.");
        }

        File parent = this.file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        try (InputStream input = stream; OutputStream output = new FileOutputStream(this.file)) {
            byte[] buffer = new byte[4096];
            int read;

            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        } catch (IOException error) {
            throw new IllegalArgumentException("Could not save kits.yml to " + this.file, error);
        }
    }

    private void save() {
        try {
            this.configuration.save(this.file);
        } catch (IOException error) {
            error.printStackTrace();
        }
    }
}
