package org.unitedlands.trade.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.Location;
import org.unitedlands.trade.utils.serializers.LocationDeserializer;
import org.unitedlands.trade.utils.serializers.LocationSerializer;
import org.unitedlands.utils.United;

public class JsonUtils {

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .excludeFieldsWithoutExposeAnnotation()
            .registerTypeAdapter(Location.class, new LocationSerializer())
            .registerTypeAdapter(Location.class, new LocationDeserializer())
            .create();

    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }

    public static void writeAtomic(File file, String content) throws IOException {
        var parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs())
            throw new IOException("Could not create directory " + parent.getPath());

        var tempFile = new File(parent, file.getName() + ".tmp");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        try {
            Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static <T> T loadObjectFromFile(File file, Class<T> clazz) throws IOException {
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, clazz);
        }
    }

    public static <T> T loadObjectFromFile(File file, Type t) throws IOException {
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, t);
        }
    }

    public static <T> Map<File, T> loadAll(File directory, Class<T> clazz) {
        Map<File, T> result = new LinkedHashMap<>();

        if (!directory.exists() && !directory.mkdirs()) {
            United.logger().warning("Error creating directory " + directory.getPath());
            return result;
        }

        File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (files == null)
            return result;

        for (File file : files) {
            try {
                T obj = loadObjectFromFile(file, clazz);
                if (obj == null) {
                    United.logger().warning("Skipping empty file " + file.getPath());
                    continue;
                }
                result.put(file, obj);
            } catch (Exception ex) {
                United.logger().error("Skipping unreadable file " + file.getPath() + ": " + describe(ex));
            }
        }

        return result;
    }

    public static String describe(Exception ex) {
        return ex.getClass().getSimpleName() + (ex.getMessage() != null ? ": " + ex.getMessage() : "");
    }
}
