package me.qiooip.lazarus.modules.hologram.storage;

import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JsonHologramRepository implements HologramRepository {

    private final File hologramFile;
    private final HologramJsonCodec codec;

    public JsonHologramRepository(File hologramFile, HologramJsonCodec codec) {
        this.hologramFile = Objects.requireNonNull(hologramFile, "hologramFile");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public List<Hologram> load() {
        String content = readWholeFile(ensureFile());

        if(content == null) {
            return new ArrayList<>();
        }

        return this.codec.deserialize(content);
    }

    @Override
    public void save(List<Hologram> holograms) {
        writeString(ensureFile(), this.codec.serialize(holograms));
    }

    private File ensureFile() {
        File parent = this.hologramFile.getParentFile();

        if(parent != null && !parent.exists()) parent.mkdir();

        if(!this.hologramFile.exists()) {
            try {
                this.hologramFile.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return this.hologramFile;
    }

    private static void writeString(File file, String content) {
        try(BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(content);
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    private static String readWholeFile(File file) {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;

            while((line = reader.readLine()) != null) {
                builder.append(line);
            }

            return builder.length() != 0 ? builder.toString() : null;
        } catch(IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
