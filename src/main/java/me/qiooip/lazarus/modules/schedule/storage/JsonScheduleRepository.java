package me.qiooip.lazarus.modules.schedule.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class JsonScheduleRepository implements ScheduleRepository {

    private static final Type SCHEDULE_LIST_TYPE = new TypeToken<List<ScheduleEntry>>(){}.getType();

    private final File scheduleFile;
    private final Gson gson;

    public JsonScheduleRepository(File directory) {
        this.scheduleFile = getOrCreateFile(directory, "schedule.json");
        this.gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .enableComplexMapKeySerialization()
            .excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
            .create();
    }

    @Override
    public List<ScheduleEntry> load() {
        String content = readWholeFile(this.scheduleFile);

        if(content == null) {
            return new ArrayList<>();
        }

        return this.gson.fromJson(content, SCHEDULE_LIST_TYPE);
    }

    @Override
    public void save(List<ScheduleEntry> schedules) {
        writeString(this.scheduleFile, this.gson.toJson(schedules, SCHEDULE_LIST_TYPE));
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
