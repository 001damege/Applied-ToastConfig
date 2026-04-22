package io.github.damege.ae2cts.mixin;

import io.github.damege.ae2cts.client.sound.SoundUtils;
import io.github.damege.ae2cts.core.PersistentConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@Mixin(value = ToastComponent.class, priority = 1100)
public class ToastComponentMixin {
    @Unique
    private static final Logger LOGGER = LogManager.getLogger();

    @Inject(method = "addToast", at = @At("HEAD"))
    private void onAddToast(Toast toast, CallbackInfo ci) {
        try {
            String toastClass = toast.getClass().getName();
            if (toastClass.contains("appeng") && toastClass.contains("FinishedJobToast")) {
                String soundName = PersistentConfig.getCraftingSound();
                if (soundName != null && !soundName.isEmpty()) {
                    SoundEvent customSound = resolveCustomSound(soundName);
                    if (customSound != null) {
                        final SoundEvent finalCustomSound = customSound;
                        var mc = Minecraft.getInstance();
                        try {
                            mc.tell(() -> {
                                try {
                                    mc.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(finalCustomSound), 1f));
                                } catch (Exception e) {
                                    LOGGER.debug("[AE2-CTS] Scheduled play failed", e);
                                }
                            });
                        } catch (Exception e) {
                            LOGGER.debug("[AE2-CTS] Scheduled execution failed", e);
                            try {
                                mc.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(finalCustomSound), 1f));
                            } catch (Exception ex) {
                                LOGGER.debug("[AE2-CTS] Immediate play also failed", ex);
                            }
                        }
                    } else {
                        LOGGER.debug("[AE2-CTS] Sound not found: {}", soundName);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.debug("[AE2-CTS] Error in addToast", e);
        }
    }

    @Unique
    private SoundEvent resolveCustomSound(String name) {
        try {
            Class<?> enumClass = Class.forName("io.github.damege.ae2cts.api.CraftingToastSound");
            for (Object constant : enumClass.getEnumConstants()) {
                if (constant.toString().equalsIgnoreCase(name)) {
                    Object obj = enumClass.getMethod("getSoundEvent").invoke(constant);
                    if (obj instanceof SoundEvent) {
                        return (SoundEvent) obj;
                    }
                }
            }
        } catch (Exception ignored) {}

        return SoundUtils.getSoundEvent(name);
    }

    @Unique
    private void removeFinalModifier(Field field) {
        try {
            if (Modifier.isFinal(field.getModifiers())) {
                Field modifiersField = Field.class.getDeclaredField("modifiers");
                modifiersField.setAccessible(true);
                modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            }
        } catch (Exception e) {
            LOGGER.error("[AE2-CTS] Could not remove final modifier", e);
        }
    }

    @Unique
    private void setSoundField(Field field, Toast toast, SoundEvent customSound) throws IllegalAccessException {
        removeFinalModifier(field);
        if (Modifier.isStatic(field.getModifiers())) {
            field.set(null, customSound);
        } else {
            field.set(toast, customSound);
        }
    }
}
