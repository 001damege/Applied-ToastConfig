package io.github.damege.ae2cts.client.commands;

import io.github.damege.ae2cts.gui.config.CraftingSoundConfigScreen;
import net.minecraft.client.Minecraft;

public final class ClientCommands {
    private ClientCommands() {
    }

    public static void openConfigScreen() {
        Minecraft mc = Minecraft.getInstance();
        mc.tell(() -> mc.setScreen(new CraftingSoundConfigScreen(mc.screen)));
    }
}
