package io.github.damege.ae2cts.client;

import com.mojang.brigadier.CommandDispatcher;
import io.github.damege.ae2cts.AE2CTS;
import io.github.damege.ae2cts.client.commands.ClientCommands;
import io.github.damege.ae2cts.client.sound.SoundUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = AE2CTS.MOD_ID)
public class ClientCommandRegistration {
    @SubscribeEvent
    public static void register(final RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> stack = event.getDispatcher();

        stack.register(Commands.literal("aects").executes(ctx -> executeConfigCommand()));
        stack.register(Commands.literal("aects_config").executes(ctx -> executeConfigCommand()));
        stack.register(Commands.literal("aects_sounds").executes(ctx -> executeSoundsCommand()));
    }

    private static int executeConfigCommand() {
        Minecraft.getInstance().tell(ClientCommands::openConfigScreen);
        return 1;
    }

    private static int executeSoundsCommand() {
        Minecraft.getInstance().tell(SoundUtils::listAllSounds);
        return 1;
    }
}
