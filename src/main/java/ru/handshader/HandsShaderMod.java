package ru.handshader;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

public class HandsShaderMod implements ClientModInitializer {
    public static boolean enabled = true;
    public static NoiseShader shader;

    @Override
    public void onInitializeClient() {
        shader = new NoiseShader();

        // Команда для включения/выключения
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("handshader")
                .executes(context -> {
                    enabled = !enabled;
                    context.getSource().sendFeedback(Text.literal("Hands Shader: " + (enabled ? "§aON" : "§cOFF")));
                    return 1;
                })
            );
        });
    }
}
