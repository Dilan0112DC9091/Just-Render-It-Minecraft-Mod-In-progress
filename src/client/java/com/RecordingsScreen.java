package com.dilandev.just_render_it.client;

import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class RecordingsScreen extends Screen {
    private final Screen lastScreen;
    private RecordingsList list;
    private Button downloadButton;
    private Button renderButton;
    private boolean ffmpegExists = false;
    private String downloadStatus = "";

    public RecordingsScreen(Screen lastScreen) {
        super(Component.literal("Grabaciones Pendientes"));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        super.init();
        checkFFmpeg();

        this.list = new RecordingsList(this.minecraft, this.width, this.height, 75, this.height - 80, 24);
        this.addWidget(this.list);
        this.loadRecordings();

        if (!ffmpegExists) {
            this.downloadButton = this.addRenderableWidget(Button.builder(
                    Component.literal("JustRenderIt didn't find ffmpeg, do you want to install it?"),
                    button -> openWarningScreen()
            ).bounds(this.width / 2 - 200, 40, 400, 20).build());
        }

        // Botón de renderizado con lógica de seguridad Iris/OptiFine
        this.renderButton = this.addRenderableWidget(Button.builder(Component.literal("Renderizar Grabación"), button -> {
            // Lógica de renderizado asíncrono irá aquí
        }).bounds(this.width / 2 - 100, this.height - 60, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> {
            if (this.minecraft != null) this.minecraft.setScreen(this.lastScreen);
        }).bounds(this.width / 2 - 100, this.height - 30, 200, 20).build());

        checkShaderCompatibility();
    }

    private void checkShaderCompatibility() {
        if (FabricLoader.getInstance().isModLoaded("optifabric") || FabricLoader.getInstance().isModLoaded("optifine")) {
            this.downloadStatus = "§c¡ADVERTENCIA: OptiFine no es soportado como shader loader!";
            this.renderButton.active = false;
        } else if (!IrisApi.getInstance().isIrisPresent()) {
            this.downloadStatus = "§eSe requiere Iris Shaders instalado.";
            this.renderButton.active = false;
        } else {
            this.downloadStatus = "§aSistema listo para renderizado con Iris.";
            this.renderButton.active = true;
        }
    }

    private void checkFFmpeg() {
        File ffmpegFile = new File(FabricLoader.getInstance().getGameDir().toFile(), "just-render-it/bin/ffmpeg.exe");
        this.ffmpegExists = ffmpegFile.exists();
    }

    private void openWarningScreen() {
        if (this.minecraft == null) return;
        this.minecraft.execute(() -> this.minecraft.setScreen(new ConfirmScreen(
            (confirmed) -> {
                if (confirmed) { this.minecraft.setScreen(this); startFFmpegDownload(); }
                else { this.minecraft.setScreen(this); openManualFileChooser(); }
            },
            Component.literal("§6§lInstalar FFmpeg desde GitHub"),
            Component.literal("§7Link oficial: §bbis.dev/ffmpeg-latest"),
            Component.literal("Confirm"),
            Component.literal("Denegate / Manual")
        )));
    }

    private void startFFmpegDownload() {
        if (downloadButton != null) downloadButton.active = false;
        downloadStatus = "Descargando y extrayendo FFmpeg...";
        new Thread(() -> {
            try {
                File binFolder = new File(FabricLoader.getInstance().getGameDir().toFile(), "just-render-it/bin");
                if (!binFolder.exists()) binFolder.mkdirs();
                File zipFile = new File(binFolder, "ffmpeg_download.zip");
                URL url = new URL("https://github.com/BtbN/FFmpeg-Builds/releases/download/latest/ffmpeg-master-latest-win64-gpl.zip");
                try (BufferedInputStream in = new BufferedInputStream(url.openStream()); FileOutputStream fos = new FileOutputStream(zipFile)) {
                    byte[] buffer = new byte[4096]; int read;
                    while ((read = in.read(buffer)) != -1) fos.write(buffer, 0, read);
                }
                try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
                    ZipEntry entry;
                    while ((entry = zis.getNextEntry()) != null) {
                        if (entry.getName().endsWith("ffmpeg.exe")) {
                            try (FileOutputStream fos = new FileOutputStream(new File(binFolder, "ffmpeg.exe"))) {
                                zis.transferTo(fos);
                            } break;
                        }
                    }
                }
                zipFile.delete();
                this.ffmpegExists = true;
                this.downloadStatus = "FFmpeg instalado con éxito! :D";
                refreshScreen();
            } catch (Exception e) { this.downloadStatus = "Error en descarga. Selecciona manualmente."; }
        }).start();
    }

    private void openManualFileChooser() {
        new Thread(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Executable (*.exe)", "exe"));
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                // (Aquí tu lógica de copia de archivo manual existente)
                refreshScreen();
            }
        }).start();
    }

    private void refreshScreen() { if (this.minecraft != null) this.minecraft.execute(this::init); }

    private void loadRecordings() {
        File folder = new File(FabricLoader.getInstance().getGameDir().toFile(), "just-render-it/recordings");
        if (folder.exists() && folder.isDirectory()) {
            for (File f : folder.listFiles()) if (f.isDirectory()) this.list.addRecordingEntry(new RecordingEntry(f.getName()));
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        this.list.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        if (!downloadStatus.isEmpty()) guiGraphics.drawCenteredString(this.font, this.downloadStatus, this.width / 2, this.height - 65, 0xFFFF55);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    class RecordingsList extends ObjectSelectionList<RecordingEntry> {
        public RecordingsList(Minecraft mc, int w, int h, int top, int bot, int itemH) { super(mc, w, h, top, bot, itemH); }
        public void addRecordingEntry(RecordingEntry e) { this.addEntry(e); }
    }

    class RecordingEntry extends ObjectSelectionList.Entry<RecordingEntry> {
        private final String folderName;
        public RecordingEntry(String folderName) { this.folderName = folderName; }
        @Override
        public void render(GuiGraphics g, int i, int top, int left, int w, int h, int mx, int my, boolean hover, float pt) {
            int color = (RecordingsScreen.this.list.getSelected() == this) ? 0xFFFF55 : (hover ? 0xA0A0A0 : 0xFFFFFF);
            g.drawString(RecordingsScreen.this.font, this.folderName, left + 5, top + 6, color);
        }
        @Override
        public boolean mouseClicked(double mx, double my, int b) { RecordingsScreen.this.list.setSelected(this); return true; }
        @Override
        public Component getNarration() { return Component.literal(this.folderName); }
    }
}

// (\ /)   (Just more code... boring no?)
// ( . .) /
// (")(")