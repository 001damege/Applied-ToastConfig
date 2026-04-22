package io.github.damege.ae2cts.client;

import io.github.damege.ae2cts.AE2CTS;
import io.github.damege.ae2cts.client.commands.ClientCommands;
import io.github.damege.ae2cts.client.sound.SoundUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = AE2CTS.MOD_ID)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientChat(ClientChatEvent event) {
        String msg = event.getMessage().trim();

        if (msg.equalsIgnoreCase("/aects_config") || msg.equalsIgnoreCase("/aects")) {
            event.setCanceled(true);
            ClientCommands.openConfigScreen();
        } else if (msg.equalsIgnoreCase("/aects_sounds")) {
            event.setCanceled(true);
            SoundUtils.listAllSounds();
        }
    }
}
