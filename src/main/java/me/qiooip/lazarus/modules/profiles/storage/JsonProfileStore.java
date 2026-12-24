package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.Userdata;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

public final class JsonProfileStore implements ProfileStore {

    private final File directory;
    private final ProfileJsonCodec codec;

    public JsonProfileStore(File directory, ProfileJsonCodec codec) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public ProfileLookup find(UUID uuid) {
        File file = new File(this.directory, uuid + ".json");

        if(!file.exists()) {
            return ProfileLookup.missing();
        }

        String content = readWholeFile(file);
        if(content == null) {
            return ProfileLookup.unreadable();
        }

        return ProfileLookup.read(this.codec.deserialize(content));
    }

    @Override
    public void save(UUID uuid, Userdata userdata) {
        File file = getOrCreateFile(this.directory, uuid + ".json");
        writeString(file, this.codec.serialize(userdata));
    }

    @Override
    public void deleteAll() {
        this.directory.delete();
    }

    private static File getOrCreateFile(File parent, String name) {
        File file = new File(parent, name);

        if(!parent.exists()) parent.mkdir();

        if(!file.exists()) {
            try {
                file.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return file;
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
