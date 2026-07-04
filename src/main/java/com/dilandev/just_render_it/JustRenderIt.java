package com.dilandev.just_render_it;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;

public class JustRenderIt implements ModInitializer {
    public static final String MOD_ID = "just-render-it";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("¡Inicializando Just Render It - Preparando entorno básico!");

        // Crear automáticamente la carpeta del mod para que el usuario sepa dónde poner FFmpeg
        try {
            File gameDir = FabricLoader.getInstance().getGameDir().toFile();
            File binFolder = new File(gameDir, "just-render-it/bin");
            
            if (!binFolder.exists()) {
                if (binFolder.mkdirs()) {
                    LOGGER.info("Carpeta del sistema creada con éxito en: " + binFolder.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            LOGGER.error("No se pudo inicializar la carpeta de almacenamiento de Just Render It: ", e);
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}

// (\ /)   (What are you searching for?)
// ( . .) /
// (")(")