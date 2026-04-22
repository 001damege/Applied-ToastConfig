package io.github.damege.ae2cts.api;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

@RequiredArgsConstructor
@Getter
public enum CraftingToastSound {
    EXPERIENCE("Exp Orb", SoundEvents.EXPERIENCE_ORB_PICKUP),
    LEVEL_UP("Level Up", SoundEvents.PLAYER_LEVELUP),
    ANVIL("Anvil", SoundEvents.ANVIL_USE),
    BELL("Bell", SoundEvents.BELL_BLOCK),
    VILLAGER_YES("Villager", SoundEvents.VILLAGER_YES),
    ENDER_EYE("Ender EYE", SoundEvents.ENDER_EYE_LAUNCH),
    SILENT("No Sound", null);

    private final String displayName;
    private final SoundEvent soundEvent;

    public boolean hasSound() {
        return this != SILENT;
    }
}
