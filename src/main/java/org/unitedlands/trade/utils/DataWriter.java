package org.unitedlands.trade.utils;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.unitedlands.utils.United;

public class DataWriter {

    private static final long TIMEOUT_SECONDS = 10;

    private final Plugin plugin;
    private final ExecutorService executor;
    private final Map<File, PendingOperation> pending = new HashMap<>();

    private static class PendingOperation {
        String content;
        final List<Consumer<Boolean>> callbacks = new ArrayList<>();
    }

    public DataWriter(Plugin plugin) {
        this.plugin = plugin;
        this.executor = Executors.newSingleThreadExecutor(runnable -> {
            var thread = new Thread(runnable, plugin.getName() + "-DataWriter");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void save(File file, Object obj) {
        save(file, obj, null);
    }

    public void save(File file, Object obj, Consumer<Boolean> callback) {
        enqueue(file, JsonUtils.toJson(obj), callback);
    }

    public void delete(File file, Consumer<Boolean> callback) {
        enqueue(file, null, callback);
    }

    private void enqueue(File file, String content, Consumer<Boolean> callback) {
        boolean submit;
        synchronized (pending) {
            var operation = pending.get(file);
            submit = operation == null;
            if (submit) {
                operation = new PendingOperation();
                pending.put(file, operation);
            }
            operation.content = content;
            if (callback != null)
                operation.callbacks.add(callback);
        }

        if (submit) {
            try {
                executor.execute(() -> process(file));
            } catch (RejectedExecutionException ex) {
                process(file);
            }
        }
    }

    private void process(File file) {
        PendingOperation operation;
        synchronized (pending) {
            operation = pending.remove(file);
        }
        if (operation == null)
            return;

        boolean success;
        try {
            if (operation.content == null) {
                Files.deleteIfExists(file.toPath());
            } else {
                JsonUtils.writeAtomic(file, operation.content);
            }
            success = true;
        } catch (Exception ex) {
            United.logger().error("Failed to " + (operation.content == null ? "delete " : "write ") + file.getPath()
                    + ": " + JsonUtils.describe(ex));
            success = false;
        }

        if (operation.callbacks.isEmpty() || !plugin.isEnabled())
            return;

        final boolean result = success;
        Bukkit.getScheduler().runTask(plugin, () -> operation.callbacks.forEach(callback -> callback.accept(result)));
    }

    public void flush() {
        try {
            executor.submit(() -> {
            }).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (RejectedExecutionException ex) {
            return;
        } catch (Exception ex) {
            United.logger().error("Timed out waiting for pending data writes: " + JsonUtils.describe(ex));
        }
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                synchronized (pending) {
                    United.logger().error("Data writer did not finish in time, unsaved files: " + pending.keySet());
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
