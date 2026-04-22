package io.github.damege.ae2cts.core;

import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PersistentConfig {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Path filePath;
    private static String craftingSound = "ae2cts:crafting_complete";
    private static boolean initialized = false;

    private PersistentConfig() {
    }

    public static void init() {
        if (initialized) {
            return;
        }

        try {
            Path cfgDir = FMLPaths.CONFIGDIR.get();
            Files.createDirectories(cfgDir);
            filePath = cfgDir.resolve("ae2cts_sound.txt");
            if (Files.exists(filePath)) {
                String text = Files.readString(filePath, StandardCharsets.UTF_8).trim();
                if (!text.isEmpty()) {
                    craftingSound = normalizeSound(text);
                }
            } else {
                save(craftingSound);
            }
            initialized = true;
        } catch (IOException e) {
            LOGGER.error("[AE2-CTS] Failed to initialize config", e);
            initialized = true;
        }
    }

    private static String normalizeSound(String input) {
        if (input == null || input.isEmpty()) {
            return "ae2cts:crafting_complete";
        }

        input = input.trim();
        if (input.contains(":")) {
            return input;
        }

        if (isEnumName(input)) {
            return input;
        }

        if (input.endsWith(".ogg")) {
            input = input.substring(0, input.length() - 4);
        }
        return "ae2cts:" + input;
    }

    private static boolean isEnumName(String input) {
        try {
            Class<?> enumClass = Class.forName("io.github.damege.ae2cts.api.CraftingToastSound");
            for (Object constant : enumClass.getEnumConstants()) {
                if (constant.toString().equalsIgnoreCase(input)) {
                    return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    public static String getCraftingSound() {
        if (!initialized) {
            init();
        }
        return craftingSound;
    }

    public static void save(String name) {
        try {
            if (filePath == null) {
                filePath = FMLPaths.CONFIGDIR.get().resolve("ae2cts_sound.txt");
            }

            String normalized = normalizeSound(name);
            craftingSound = normalized;
            Files.writeString(filePath, normalized, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("[AE2-CTS] Failed to save config", e);
        }
    }
}
