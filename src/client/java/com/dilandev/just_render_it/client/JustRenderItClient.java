package com.dilandev.just_render_it.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import com.dilandev.just_render_it.JustRenderIt;
import org.lwjgl.glfw.GLFW;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class JustRenderItClient implements ClientModInitializer {
    
    public static KeyMapping recordKeyBinding;
    public static boolean isRecording = false;
    public static File currentRecordingDir = null;

    @Override
    public void onInitializeClient() {
        JustRenderIt.LOGGER.info("¡Inicializando Just Render It - Modo Cliente Activo!");
        
        registerKeyBindings();
        registerKeyEvents();
    }

    private void registerKeyBindings() {
        recordKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.just-render-it.record",
            GLFW.GLFW_KEY_G,            
            "category.just-render-it.general"
        ));
        
        JustRenderIt.LOGGER.info("Tecla 'G' registrada exitosamente para iniciar el renderizado.");
    }

    private void registerKeyEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (recordKeyBinding.consumeClick()) {
                if (client.player == null) return;

                isRecording = !isRecording;
                
                if (isRecording) {
                    // 1. Generar un nombre único basado en la fecha y hora actual
                    String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());
                    File gameDir = FabricLoader.getInstance().getGameDir().toFile();
                    
                    currentRecordingDir = new File(gameDir, "just-render-it/recordings/rec_" + timestamp);
                    
                    if (!currentRecordingDir.exists()) {
                        currentRecordingDir.mkdirs();
                    }

                    // Enviar mensaje encima de la barra de inventario (ActionBar = true)
                    client.player.displayClientMessage(Component.literal(
                        "§aRecording started... use G again to stop the recording"
                    ), true);
                } else {
                    // Enviar mensaje de parada encima de la barra de inventario (ActionBar = true)
                    client.player.displayClientMessage(Component.literal(
                        "§cRecording stopped! thank you for letting me record your video :D"
                    ), true);
                    
                    currentRecordingDir = null;
                }
            }
        });
    }
}

//  (\_/)   (interesting... what are you searching for? cuz I need more soda to keep going with this mod xd)
// (='.'=) /
//(")_(")_/