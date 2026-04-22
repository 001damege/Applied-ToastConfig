package io.github.damege.ae2cts;

import io.github.damege.ae2cts.core.ModSoundEvents;
import io.github.damege.ae2cts.core.PersistentConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(AE2CTS.MOD_ID)
public class AE2CTS {
    public static final String MOD_ID = "ae2cts";

    public AE2CTS(IEventBus eventBus) {
        ModSoundEvents.DR.register(eventBus);
        eventBus.addListener(this::commonSetup);
    }

    public static ResourceLocation makeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        PersistentConfig.init();
    }
}
