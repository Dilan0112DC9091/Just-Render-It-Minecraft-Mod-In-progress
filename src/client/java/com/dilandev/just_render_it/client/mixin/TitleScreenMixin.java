package com.dilandev.just_render_it.client.mixin;

import com.dilandev.just_render_it.JustRenderIt;
import com.dilandev.just_render_it.client.RecordingsScreen;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    // Registramos tu textura personalizada apuntando a los recursos de tu mod
    private static final ResourceLocation CUSTOM_BUTTON_ICON = new ResourceLocation(JustRenderIt.MOD_ID, "textures/gui/recordings_btn.png");

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        // Posición: Justo al lado derecho de Singleplayer
        int buttonX = this.width / 2 + 104;
        int buttonY = this.height / 4 + 48; 

        // Añadimos el botón usando tu textura recordings_btn.png
        this.addRenderableWidget(new ImageButton(
            buttonX, buttonY, 
            20, 20,              // Tamaño del botón en pantalla
            0, 0,                // Empezar a leer la textura desde la esquina superior izquierda (0,0)
            20,                  // Bajar 20 píxeles en la textura cuando el mouse esté encima (Hover)
            CUSTOM_BUTTON_ICON, 
            20, 40,              // Tamaño total del archivo de imagen (Ancho, Alto)
            button -> {
                if (this.minecraft != null) {
                    // Abrimos de forma real tu nueva pantalla pasando 'this' como la pantalla anterior
                    this.minecraft.setScreen(new RecordingsScreen(this));
                }
            },
            Component.literal("Ver Grabaciones Pendientes") // Tooltip al pasar el mouse
        ));
    }
}