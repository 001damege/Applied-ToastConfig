package io.github.damege.ae2cts.core;

import io.github.damege.ae2cts.AE2CTS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSoundEvents {
    public static final DeferredRegister<SoundEvent> DR = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, AE2CTS.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CRAFTING_COMPLETE = DR.register("crafting_complete",
            () -> SoundEvent.createFixedRangeEvent(AE2CTS.makeId("crafting_complete"), 16f));
}
