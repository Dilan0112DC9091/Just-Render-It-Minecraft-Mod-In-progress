package com.dilandev.just_render_it.render;

import com.dilandev.just_render_it.data.DataRecorder;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class RenderController {
    // Lista para cargar los datos del .bin
    public static List<DataRecorder.FrameData> loadedFrames = new ArrayList<>();

    public static void loadRecording(File binFile) {
        loadedFrames.clear();
        try (DataInputStream dis = new DataInputStream(new FileInputStream(binFile))) {
            while (dis.available() > 0) {
                loadedFrames.add(new DataRecorder.FrameData(
                    dis.readDouble(), dis.readDouble(), dis.readDouble(), 
                    dis.readFloat(), dis.readFloat()
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}