package com.dilandev.just_render_it.client.mixin;

import com.dilandev.just_render_it.client.JustRenderItClient;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.io.File;

@Mixin(RenderTarget.class)
public class RenderTargetMixin {

    private static int frameCounter = 0;

    @Inject(method = "bindWrite", at = @At("TAIL"))
    private void onBindWrite(boolean setViewport, CallbackInfo ci) {
        // Si el botón G activó la grabación y tenemos una carpeta lista...
        if (JustRenderItClient.isRecording && JustRenderItClient.currentRecordingDir != null) {
            Minecraft mc = Minecraft.getInstance();
            
            // Solo capturamos si estamos dentro del juego renderizando el mundo
            if (mc.level != null && mc.getMainRenderTarget() != null) {
                RenderTarget renderTarget = (RenderTarget) (Object) this;
                
                // Creamos una imagen nativa con el tamaño actual de la pantalla de Minecraft
                try (NativeImage nativeImage = new NativeImage(renderTarget.width, renderTarget.height, false)) {
                    // Descargamos los píxeles directamente desde el búfer de la GPU
                    nativeImage.downloadTexture(0, false);
                    
                    // Formateamos el nombre del archivo para que queden ordenados (ej: frame_00001.png)
                    String frameName = String.format("frame_%05d.png", frameCounter++);
                    File frameFile = new File(JustRenderItClient.currentRecordingDir, frameName);
                    
                    // Guardamos la foto en segundo plano (asíncrono simulado por el sistema de IO de Minecraft)
                    nativeImage.writeToFile(frameFile);
                    
                } catch (Exception e) {
                    // Si algo falla con la tarjeta de video, lo atrapamos silenciosamente
                }
            }
        } else {
            // Si no estamos grabando, reiniciamos el contador de frames para la próxima sesión
            frameCounter = 0;
        }
    }
}

//      (\_/)   (■_■) (Hello! This is the Photographer Rabbit, here to help you capture your Minecraft adventures!)
//     (='.'=) /
//    (")_(")_/