package io.github.damege.ae2cts.client.sound;

import io.github.damege.ae2cts.AE2CTS;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public final class SoundUtils {
    private static final Logger LOGGER = LogManager.getLogger();

    private SoundUtils() {
    }

    @Nullable
    public static ResourceLocation toResourceLocation(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        input = input.trim();
        String namespace;
        String path;
        int colon = input.indexOf(':');
        if (colon >= 0) {
            namespace = input.substring(0, colon).toLowerCase(Locale.ROOT);
            path = input.substring(colon + 1);
        } else {
            namespace = AE2CTS.MOD_ID;
            path = input;
        }

        int dot = path.lastIndexOf('.');
        if (dot > 0) {
            path = path.substring(0, dot);
        }

        path = path.replace('\\', '/');
        if (path.startsWith("/")) {
            path = path.substring(1);
        }

        if (path.isEmpty()) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    @Nullable
    public static SoundEvent getSoundEvent(String input) {
        ResourceLocation rl = toResourceLocation(input);
        if (rl == null) {
            return null;
        }

        SoundEvent event = BuiltInRegistries.SOUND_EVENT.get(rl);
        if (event != null) {
            return event;
        }

        if (!rl.getNamespace().equals("minecraft")) {
            ResourceLocation mcRl = ResourceLocation.withDefaultNamespace(rl.getPath());
            event = BuiltInRegistries.SOUND_EVENT.get(mcRl);
            return event;
        }
        return null;
    }

    public static void playClientSound(String name, float volume, float pitch) {
        SoundEvent event = getSoundEvent(name);
        if (event == null) {
            return;
        }

        var mc = Minecraft.getInstance();
        mc.tell(() -> {
            if (mc.player != null) {
                mc.player.playSound(event, volume, pitch);
            }
        });
    }

    public static void playClientSound(String name) {
        playClientSound(name, 1f, 1f);
    }

    public static void listAllSounds() {
        try {
            BuiltInRegistries.SOUND_EVENT.forEach(event -> {
                ResourceLocation rl = BuiltInRegistries.SOUND_EVENT.getKey(event);
                if (rl != null) {
                    LOGGER.info("[SoundUtils] {}", rl);
                }
            });
        } catch (Exception e) {
            LOGGER.error("[SoundUtils] Error listing sounds", e);
        }
    }
}
