package com.ghostcoords.config;

import com.ghostcoords.GhostCoordsClient;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class AsyncFileIO {
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(runnable ->
            Thread.ofPlatform()
                    .daemon(true)
                    .name("GhostCoords-IO")
                    .unstarted(runnable)
    );

    private AsyncFileIO() {
    }

    public static void writeAtomicUtf8Async(Path target, String content) {
        if (IO_EXECUTOR.isShutdown()) {
            writeAtomicUtf8Sync(target, content);
            return;
        }
        IO_EXECUTOR.execute(() -> writeAtomicUtf8Sync(target, content));
    }

    public static void writeAtomicUtf8Sync(Path target, String content) {
        Path tempPath = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(tempPath, content, StandardCharsets.UTF_8);
            try {
                Files.move(tempPath, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempPath, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            GhostCoordsClient.LOGGER.error("[GhostCoords] Failed to write {}", target.getFileName(), e);
            try {
                Files.deleteIfExists(tempPath);
            } catch (Exception ignored) {
            }
        }
    }

    public static void shutdownAndFlush() {
        IO_EXECUTOR.shutdown();
        try {
            if (!IO_EXECUTOR.awaitTermination(3, TimeUnit.SECONDS)) {
                GhostCoordsClient.LOGGER.warn("[GhostCoords] Timed out waiting for background I/O to finish");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
