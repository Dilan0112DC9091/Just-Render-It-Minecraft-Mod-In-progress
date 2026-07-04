package com.dilandev.just_render_it.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;

public class RenderOptionsScreen extends Screen {
    private final Screen lastScreen;
    private final String recordingName;
    
    // Settings
    private boolean rayTracingEnabled = false;

    public RenderOptionsScreen(Screen lastScreen, String recordingName) {
        super(Component.literal("Render Settings"));
        this.lastScreen = lastScreen;
        this.recordingName = recordingName;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int btnWidth = 200;

        // Resolution Button
        this.addRenderableWidget(Button.builder(Component.literal("Resolution: 1920x1080"), b -> {})
            .bounds(centerX - (btnWidth / 2), 40, btnWidth, 20).build());

        // Ray Tracing Button
        this.addRenderableWidget(Button.builder(Component.literal("Ray Tracing: " + (rayTracingEnabled ? "ON" : "OFF")), b -> {
            rayTracingEnabled = !rayTracingEnabled;
            b.setMessage(Component.literal("Ray Tracing: " + (rayTracingEnabled ? "ON" : "OFF")));
        }).bounds(centerX - (btnWidth / 2), 70, btnWidth, 20).build());

        // Start Render Button
        this.addRenderableWidget(Button.builder(Component.literal("Start Massive Render!"), b -> {
            System.out.println("Starting render for: " + recordingName + " with RT: " + rayTracingEnabled);
            this.minecraft.setScreen(null); 
        }).bounds(centerX - (btnWidth / 2), this.height - 40, btnWidth, 20).build());
        
        // Back Button
        this.addRenderableWidget(Button.builder(Component.literal("Back"), b -> this.minecraft.setScreen(lastScreen))
            .bounds(centerX - (btnWidth / 2), this.height - 70, btnWidth, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}